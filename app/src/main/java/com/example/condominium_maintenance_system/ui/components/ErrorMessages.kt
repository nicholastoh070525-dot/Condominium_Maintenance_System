package com.example.condominium_maintenance_system.ui.components

import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.UnknownHostException

private val noNetworkMessageMarkers = listOf(
    "unable to resolve host",
    "no address associated with hostname",
    "network is unreachable",
    "no route to host",
    "no network connection"
)

internal fun Throwable.userMessage(fallback: String): String {
    if (hasNoNetworkCause()) return "No network connection. Check Wi-Fi or mobile data and try again."

    val raw = message?.takeIf { it.isNotBlank() } ?: return fallback
    val normalized = raw.lowercase()
    if (noNetworkMessageMarkers.any(normalized::contains)) {
        return "No network connection. Check Wi-Fi or mobile data and try again."
    }

    val retrySeconds = Regex("""after\s+(\d+)\s+seconds?""", RegexOption.IGNORE_CASE)
        .find(raw)
        ?.groupValues
        ?.getOrNull(1)
    return when {
        "error sending confirmation email" in normalized ||
            "error sending recovery email" in normalized ||
            "unexpected_failure" in normalized ->
            "Authentication email could not be sent. Confirm Supabase custom SMTP is enabled and the SMTP credentials and sender are valid."

        "invalid login credentials" in normalized -> "Email or password is incorrect."
        "email not confirmed" in normalized -> "Verify your email code before signing in."

        "otp_expired" in normalized ||
            "token has expired" in normalized ||
            "invalid otp" in normalized -> "Wrong verification code."

        "user already registered" in normalized ->
            "An account with this email already exists. Sign in or reset your password."

        "request timeout has expired" in normalized ||
            "request_timeout" in normalized ->
            "The request timed out. The email may still arrive, so check Inbox and Spam before trying again."

        "socket timeout" in normalized ||
            "connect timed out" in normalized ->
            "The connection timed out. Check your internet connection and try again."

        "rate limit" in normalized ||
            "too many requests" in normalized ||
            "security purposes" in normalized ->
            retrySeconds?.let {
                "Please wait $it seconds before requesting another email code."
            } ?: "Too many email requests. Please wait before requesting another code."

        else -> raw.lineSequence().firstOrNull()?.trim().orEmpty().ifBlank { fallback }
    }
}

private fun Throwable.hasNoNetworkCause(): Boolean {
    var current: Throwable? = this
    val visited = mutableSetOf<Throwable>()
    while (current != null && visited.add(current)) {
        if (current is UnknownHostException ||
            current is ConnectException ||
            current is NoRouteToHostException
        ) {
            return true
        }
        current = current.cause
    }
    return false
}
