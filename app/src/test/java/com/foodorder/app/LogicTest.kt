package com.foodorder.app

import com.foodorder.app.data.local.entity.Cart
import com.foodorder.app.data.local.entity.CartWithFood
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.domain.Pricing
import com.foodorder.app.util.Validator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LogicTest {
    private fun item(price: Int, qty: Int) = CartWithFood(
        Cart(foodId = 1, quantity = qty),
        Food(1, "Test", "desc", price, "image1", "Rice", 4.5, 0)
    )

    @Test fun subtotalAndTotalIncludeShipping() {
        val items = listOf(item(25_000, 2), item(8_000, 1))
        val subtotal = Pricing.subtotal(items)
        assertEquals(58_000, subtotal)
        assertEquals(68_000, Pricing.total(subtotal))
    }

    @Test fun emptyCartHasNoShipping() {
        assertEquals(0, Pricing.total(0))
    }

    @Test fun emailValidation() {
        assertNull(Validator.email("user@mail.com"))
        assertNotNull(Validator.email("not-an-email"))
    }

    @Test fun passwordValidation() {
        assertNull(Validator.password("abc123"))
        assertNotNull(Validator.password("abcdef"))
        assertNotNull(Validator.password("a1"))
    }

    @Test fun confirmPasswordMustMatch() {
        assertNotNull(Validator.confirmPassword("abc123", "abc124"))
        assertNull(Validator.confirmPassword("abc123", "abc123"))
    }
}
