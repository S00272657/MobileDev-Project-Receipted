package com.example.receipted.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryValidatorTest {

    @Test
    fun isBuiltIn_bills_isTrue() {
        assertTrue(CategoryValidator.isBuiltIn("Bills"))
    }

    @Test
    fun isBuiltIn_food_isFalse() {
        assertFalse(CategoryValidator.isBuiltIn("Food"))
    }

    @Test
    fun validate_goodNameAndBudget_isValid() {
        assertTrue(CategoryValidator.validate("Food", "250", listOf("Bills")).isValid)
    }

    @Test
    fun validate_blankName_showsNameError() {
        assertEquals("Enter a name", CategoryValidator.validate("", "250", emptyList()).name)
    }

    @Test
    fun validate_nameTakenDifferentCase_showsNameError() {
        val errors = CategoryValidator.validate("groceries", "250", listOf("Groceries"))
        assertEquals("There's already a category called this", errors.name)
    }

    @Test
    fun validate_zeroBudget_isAllowed() {
        assertNull(CategoryValidator.validate("Food", "0", emptyList()).budget)
    }

    @Test
    fun validate_negativeBudget_showsBudgetError() {
        assertEquals("Budget can't be negative", CategoryValidator.validate("Food", "-5", emptyList()).budget)
    }
}
