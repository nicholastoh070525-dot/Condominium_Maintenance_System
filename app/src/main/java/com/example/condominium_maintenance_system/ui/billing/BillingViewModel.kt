package com.example.condominium_maintenance_system.ui.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.condominium_maintenance_system.data.remote.SupabaseProvider
import com.example.condominium_maintenance_system.data.repository.BillingRepository
import com.example.condominium_maintenance_system.data.model.MaintenanceFee
import com.example.condominium_maintenance_system.data.model.PaymentRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import com.example.condominium_maintenance_system.ui.components.userMessage

data class BillingUiState(
    val bills: List<MaintenanceFee> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val loading: Boolean = false,
    val paying: Boolean = false,
    val lastPayment: PaymentRecord? = null,
    val error: String? = null,
    val message: String? = null
) {
    val currentBill: MaintenanceFee?
        get() = bills.firstOrNull { it.status.equals("UNPAID", ignoreCase = true) } ?: bills.firstOrNull()
}

class BillingViewModel(
    private val repository: BillingRepository = BillingRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()
    private val paymentInFlight = AtomicBoolean(false)

    fun load(residentId: String, unitId: String) {
        if (!SupabaseProvider.isConfigured) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching {
                repository.getBills(residentId, unitId) to
                    repository.getPayments(residentId, unitId)
            }
                .onSuccess { (bills, payments) ->
                    _state.update { it.copy(bills = bills, payments = payments, loading = false) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(loading = false, error = error.userMessage("Unable to load billing."))
                    }
                }
        }
    }

    fun pay(
        bill: MaintenanceFee,
        residentId: String,
        unitId: String,
        method: String,
        onSuccess: (PaymentRecord) -> Unit = {}
    ) {
        if (!paymentInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                _state.update { it.copy(paying = true, error = null) }
                runCatching { repository.payBill(bill, method) }
                    .onSuccess { payment ->
                        _state.update {
                            it.copy(
                                paying = false,
                                payments = listOf(payment) + it.payments,
                                lastPayment = payment,
                                message = "$method payment completed. Receipt ${payment.receiptNumber}."
                            )
                        }
                        onSuccess(payment)
                        load(residentId, unitId)
                    }
                    .onFailure { error ->
                        _state.update {
                            it.copy(paying = false, error = error.userMessage("Payment failed."))
                        }
                    }
            } finally {
                paymentInFlight.set(false)
            }
        }
    }
}
