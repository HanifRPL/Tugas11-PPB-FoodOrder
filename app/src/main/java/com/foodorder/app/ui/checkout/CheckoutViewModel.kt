package com.foodorder.app.ui.checkout

import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Address
import com.foodorder.app.data.local.entity.CartWithFood
import com.foodorder.app.data.repository.AddressRepository
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.data.repository.OrderRepository
import com.foodorder.app.data.session.SessionManager
import com.foodorder.app.domain.PaymentMethod
import com.foodorder.app.domain.Pricing
import com.foodorder.app.domain.toDisplayString
import com.foodorder.app.ui.common.BaseViewModel
import com.foodorder.app.util.Validator
import com.foodorder.app.util.toRupiah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddressForm(
    val recipient: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val postalCode: String = ""
)

enum class AddressField(val key: String) {
    RECIPIENT("recipient"), PHONE("phone"), ADDRESS("address"), CITY("city"), POSTAL_CODE("postal")
}

data class CheckoutUiState(
    val items: List<CartWithFood> = emptyList(),
    val subtotal: Int = 0,
    val shippingFee: Int = 0,
    val total: Int = 0,
    val form: AddressForm = AddressForm(),
    val savedAddress: Address? = null,
    val isEditing: Boolean = true,
    val errors: Map<String, String> = emptyMap(),
    val payment: PaymentMethod? = null,
    val paymentError: String? = null,
    val isPlacing: Boolean = false
)

sealed interface CheckoutEvent {
    data class Success(val orderId: Long) : CheckoutEvent
    data class Failure(val reason: String) : CheckoutEvent
}

class CheckoutViewModel(
    cartRepository: CartRepository,
    private val addressRepository: AddressRepository,
    private val orderRepository: OrderRepository,
    private val session: SessionManager
) : BaseViewModel() {

    private val _state = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _state.asStateFlow()

    private val _events = Channel<CheckoutEvent>(Channel.BUFFERED)
    val events: Flow<CheckoutEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            cartRepository.observeCart().collect { items ->
                val subtotal = Pricing.subtotal(items)
                _state.update {
                    it.copy(
                        items = items,
                        subtotal = subtotal,
                        shippingFee = Pricing.shippingFee(subtotal),
                        total = Pricing.total(subtotal)
                    )
                }
            }
        }
        viewModelScope.launch {
            addressRepository.getAddress(session.userId.value)?.let { saved ->
                _state.update {
                    it.copy(
                        form = AddressForm(saved.recipient, saved.phone, saved.address, saved.city, saved.postalCode),
                        savedAddress = saved,
                        isEditing = false
                    )
                }
            }
        }
    }

    fun onFieldChange(field: AddressField, value: String) {
        _state.update { s ->
            val f = s.form
            val updated = when (field) {
                AddressField.RECIPIENT -> f.copy(recipient = value)
                AddressField.PHONE -> f.copy(phone = value)
                AddressField.ADDRESS -> f.copy(address = value)
                AddressField.CITY -> f.copy(city = value)
                AddressField.POSTAL_CODE -> f.copy(postalCode = value)
            }
            s.copy(form = updated, errors = s.errors - field.key)
        }
    }

    fun editAddress() {
        _state.update { it.copy(isEditing = true) }
    }

    fun selectPayment(method: PaymentMethod) {
        _state.update { it.copy(payment = method, paymentError = null) }
    }

    fun saveAddress() {
        val errors = validate(_state.value.form)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        viewModelScope.launch {
            try {
                persistAddress()
                showMessage("Address saved")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showMessage("Failed to save address. Please try again.")
            }
        }
    }

    fun placeOrder() {
        val s = _state.value
        if (s.isPlacing) return
        if (s.items.isEmpty()) {
            showMessage("Your cart is empty")
            return
        }
        val needsAddress = s.isEditing || s.savedAddress == null
        if (needsAddress) {
            val errors = validate(s.form)
            if (errors.isNotEmpty()) {
                _state.update { it.copy(errors = errors) }
                showMessage("Please complete your shipping address")
                return
            }
        }
        val payment = s.payment
        if (payment == null) {
            _state.update { it.copy(paymentError = "Please select a payment method") }
            showMessage("Please select a payment method")
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isPlacing = true) }
            try {
                val address = if (needsAddress) persistAddress() else requireNotNull(s.savedAddress)
                delay(1_200) // simulated payment processing (no real payment gateway)
                val failure = simulatePayment(payment, s.total)
                if (failure != null) {
                    _events.send(CheckoutEvent.Failure(failure))
                } else {
                    val orderId = orderRepository.placeOrder(
                        userId = session.userId.value,
                        items = s.items,
                        shippingFee = s.shippingFee,
                        paymentMethod = payment.label,
                        shippingAddress = address.toDisplayString()
                    )
                    _events.send(CheckoutEvent.Success(orderId))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send(CheckoutEvent.Failure("We couldn't save your order. Please try again."))
            } finally {
                _state.update { it.copy(isPlacing = false) }
            }
        }
    }

    /** Local payment simulation. Returns a failure reason, or null when the payment "succeeds". */
    private fun simulatePayment(method: PaymentMethod, total: Int): String? =
        if (method == PaymentMethod.COD && total > Pricing.COD_LIMIT) {
            "Cash on Delivery is only available for orders up to ${Pricing.COD_LIMIT.toRupiah()}. " +
                "Please choose another payment method."
        } else null

    private suspend fun persistAddress(): Address {
        val form = _state.value.form
        val userId = session.userId.value
        val address = Address(
            userId = userId,
            recipient = form.recipient.trim(),
            phone = form.phone.trim(),
            address = form.address.trim(),
            city = form.city.trim(),
            postalCode = form.postalCode.trim()
        )
        addressRepository.save(address)
        val saved = addressRepository.getAddress(userId) ?: address
        _state.update { it.copy(savedAddress = saved, isEditing = false, errors = emptyMap()) }
        return saved
    }

    private fun validate(f: AddressForm): Map<String, String> = listOf(
        AddressField.RECIPIENT.key to Validator.required(f.recipient, "Recipient name", 3),
        AddressField.PHONE.key to Validator.phone(f.phone),
        AddressField.ADDRESS.key to Validator.required(f.address, "Address", 10),
        AddressField.CITY.key to Validator.required(f.city, "City", 2),
        AddressField.POSTAL_CODE.key to Validator.postalCode(f.postalCode)
    ).mapNotNull { (key, error) -> error?.let { key to it } }.toMap()
}
