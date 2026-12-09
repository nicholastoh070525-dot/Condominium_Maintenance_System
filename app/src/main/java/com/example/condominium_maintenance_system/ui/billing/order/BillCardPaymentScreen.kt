package com.example.condominium_maintenance_system.ui.billing.order

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.condominium_maintenance_system.data.model.BillingRules
import com.example.condominium_maintenance_system.data.model.CardPaymentFields
import com.example.condominium_maintenance_system.data.model.CardPaymentRules
import com.example.condominium_maintenance_system.data.model.MaintenanceFee
import com.example.condominium_maintenance_system.ui.components.CondoCard
import com.example.condominium_maintenance_system.ui.components.InfoBanner
import com.example.condominium_maintenance_system.ui.components.PrimaryActionButton
import com.example.condominium_maintenance_system.ui.components.SectionTitle
import com.example.condominium_maintenance_system.ui.components.GlyphType
import com.example.condominium_maintenance_system.ui.components.ScreenHeader
import com.example.condominium_maintenance_system.ui.theme.BlueDeep
import java.util.Calendar

@Composable
fun BillCardPaymentScreen(
    bill: MaintenanceFee,
    unitCode: String,
    paymentMethod: String,
    processing: Boolean,
    onBack: () -> Unit,
    onPay: () -> Unit
) {
    var cardNumber by remember { mutableStateOf(TextFieldValue()) }
    var expiry by remember { mutableStateOf(TextFieldValue()) }
    var cvv by remember { mutableStateOf("") }
    var cardholderName by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }
    val fields = CardPaymentFields(
        cardNumber = cardNumber.text,
        expiry = expiry.text,
        cvv = cvv,
        cardholderName = cardholderName
    )
    val validation = CardPaymentRules.validate(fields, Calendar.getInstance())
    val expiryError = CardPaymentRules.expiryErrorMessage(expiry.text)
    val cvvError = CardPaymentRules.cvvErrorMessage(cvv)
    val cardNumberHasInvalidCharacters =
        CardPaymentRules.hasInvalidCardNumberCharacters(cardNumber.text)
    val expiryHasInvalidCharacters = expiry.text.any {
        !it.isDigit() && it != '/'
    }
    val expiryHasInvalidMonth = CardPaymentRules.hasInvalidExpiryMonth(expiry.text)
    val expiryHasCompleteInput = expiry.text.count(Char::isDigit) >= 4
    val cvvHasInvalidCharacters = cvv.any { !it.isDigit() }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = "Card payment", onBack = onBack)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(BlueDeep, MaterialTheme.colorScheme.primary)
                                ),
                                RoundedCornerShape(26.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Text(
                            "Amount to pay",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFB9C9EE)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            bill.amount,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "${BillingRules.monthLabel(bill.month)} maintenance fee · $paymentMethod",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD8E2F6)
                        )
                        Text(
                            "Unit ${unitCode.ifBlank { "—" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD8E2F6)
                        )
                    }
                }
            }

            item {
                SectionTitle("Card details")
                Spacer(Modifier.height(8.dp))
                CondoCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = { value ->
                                cardNumber = value.limitedInput(CARD_NUMBER_INPUT_LENGTH)
                                showErrors = false
                            },
                            label = { Text("Card number") },
                            placeholder = { Text("1234 5678 9012 3456") },
                            singleLine = true,
                            isError = (showErrors || cardNumberHasInvalidCharacters) &&
                                validation.cardNumberError != null,
                            supportingText = if (showErrors || cardNumberHasInvalidCharacters) {
                                validation.cardNumberError?.let { error -> { Text(error) } }
                            } else {
                                null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            visualTransformation = CardNumberVisualTransformation,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = expiry,
                                onValueChange = { value ->
                                    expiry = value.expiryInput(EXPIRY_INPUT_LENGTH)
                                    showErrors = false
                                },
                                label = { Text("MM/YY") },
                                singleLine = true,
                                isError = (
                                    showErrors ||
                                        expiryHasInvalidCharacters ||
                                        expiryHasInvalidMonth ||
                                        expiryHasCompleteInput
                                    ) &&
                                    validation.expiryError != null,
                                supportingText = if (
                                    showErrors ||
                                    expiryHasInvalidCharacters ||
                                    expiryHasInvalidMonth ||
                                    expiryHasCompleteInput
                                ) {
                                    expiryError?.let { error -> { Text(error) } }
                                } else {
                                    null
                                },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                visualTransformation = ExpiryVisualTransformation,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = cvv,
                                onValueChange = {
                                    cvv = it.take(CardPaymentRules.CVV_LENGTH)
                                    showErrors = false
                                },
                                label = { Text("CVV") },
                                singleLine = true,
                                isError = (showErrors || cvvHasInvalidCharacters) &&
                                    validation.cvvError != null,
                                supportingText = if (showErrors || cvvHasInvalidCharacters) {
                                    cvvError?.let { error -> { Text(error) } }
                                } else {
                                    null
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        OutlinedTextField(
                            value = cardholderName,
                            onValueChange = {
                                cardholderName = it
                                showErrors = false
                            },
                            label = { Text("Name on card") },
                            singleLine = true,
                            isError = showErrors && validation.cardholderNameError != null,
                            supportingText = if (showErrors) {
                                validation.cardholderNameError?.let { error -> { Text(error) } }
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }

            item {
                InfoBanner(
                    title = "Card details stay private",
                    body = "Card information is checked only for this simulated payment and is not saved.",
                    glyph = GlyphType.SHIELD
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                PrimaryActionButton(
                    text = if (processing) "Processing payment…" else "Pay",
                    enabled = !processing,
                    onClick = {
                        if (validation.canPay) {
                            onPay()
                        } else {
                            showErrors = true
                        }
                    }
                )
            }
        }
    }
}

internal fun TextFieldValue.limitedInput(maxCharacters: Int): TextFieldValue {
    if (text.length <= maxCharacters) return this
    val limitedText = text.take(maxCharacters)
    return copy(
        text = limitedText,
        selection = TextRange(selection.start.coerceAtMost(limitedText.length))
    )
}

internal fun TextFieldValue.expiryInput(maxDigits: Int): TextFieldValue {
    if (text.any { !it.isDigit() && it != '/' }) {
        return limitedInput(maxDigits)
    }
    val digits = text.filter(Char::isDigit).take(maxDigits)
    val cursorDigits = text.take(selection.end).count(Char::isDigit)
    return copy(
        text = digits,
        selection = TextRange(cursorDigits.coerceIn(0, digits.length))
    )
}

internal val CardNumberVisualTransformation = VisualTransformation { text ->

    if (text.text.length <= CardPaymentRules.CARD_NUMBER_LENGTH &&
        text.text.all(Char::isDigit)
    ) {
        TransformedText(
            AnnotatedString(CardPaymentRules.formatCardNumber(text.text)),
            CardNumberOffsetMapping
        )
    } else {
        TransformedText(text, OffsetMapping.Identity)
    }
}

internal object CardNumberOffsetMapping : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        val safeOffset = offset.coerceIn(0, CardPaymentRules.CARD_NUMBER_LENGTH)
        return safeOffset + ((safeOffset - 1).coerceAtLeast(0) / 4)
    }

    override fun transformedToOriginal(offset: Int): Int {
        val formattedLength = CardPaymentRules.CARD_NUMBER_LENGTH + 3
        val safeOffset = offset.coerceIn(0, formattedLength)
        return (safeOffset - safeOffset / 5)
            .coerceIn(0, CardPaymentRules.CARD_NUMBER_LENGTH)
    }
}

internal val ExpiryVisualTransformation = VisualTransformation { text ->
    if (text.text.length <= 4 && text.text.all(Char::isDigit)) {
        TransformedText(
            AnnotatedString(CardPaymentRules.formatExpiry(text.text)),
            ExpiryOffsetMapping
        )
    } else {
        TransformedText(text, OffsetMapping.Identity)
    }
}

internal object ExpiryOffsetMapping : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int {
        val safeOffset = offset.coerceIn(0, 4)
        return if (safeOffset <= 2) safeOffset else safeOffset + 1
    }

    override fun transformedToOriginal(offset: Int): Int {
        val safeOffset = offset.coerceIn(0, 5)
        return (if (safeOffset <= 2) safeOffset else safeOffset - 1).coerceAtMost(4)
    }
}

private const val CARD_NUMBER_INPUT_LENGTH = CardPaymentRules.CARD_NUMBER_LENGTH
private const val EXPIRY_INPUT_LENGTH = 4
