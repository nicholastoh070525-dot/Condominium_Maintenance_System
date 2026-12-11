package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.ui.components.userMessage
import java.net.ConnectException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorRulesTest {
    @Test
    fun otpExpiredErrorNeverAppearsInUi() {
        assertEquals(
            "Wrong verification code.",
            IllegalStateException("otp_expired").userMessage("Something went wrong.")
        )
    }

    @Test
    fun dnsFailureShowsNoNetworkConnectionMessage() {
        val error = UnknownHostException(
            "Unable to resolve host \"oprxmjrjehzojfodmsmh.supabase.co\": " +
                "No address associated with hostname"
        )

        assertEquals(
            "No network connection. Check Wi-Fi or mobile data and try again.",
            error.userMessage("Something went wrong.")
        )
    }

    @Test
    fun wrappedConnectionFailureShowsNoNetworkConnectionMessage() {
        val error = IllegalStateException(
            "HTTP request failed",
            ConnectException("Network is unreachable")
        )

        assertEquals(
            "No network connection. Check Wi-Fi or mobile data and try again.",
            error.userMessage("Something went wrong.")
        )
    }

    @Test
    fun socketTimeoutHidesRawRequestUrl() {
        val error = IllegalStateException(
            "Socket timeout has expired [url=https://oprxmjrjehzojfodmsmh.supabase.co/rest/v1/condotrack_notifications]"
        )

        assertEquals(
            "The connection timed out. Check your internet connection and try again.",
            error.userMessage("Something went wrong.")
        )
    }
}
