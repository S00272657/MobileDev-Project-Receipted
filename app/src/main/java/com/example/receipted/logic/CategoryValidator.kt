package com.example.receipted.logic

data class CategoryErrors(
    val name: String? = null,
    val budget: String? = null
) {
    val isValid: Boolean
        get() = name == null && budget == null
}

object CategoryValidator {

    // mark as paid puts expenses in these two, so they can't be renamed or deleted
    private val builtInNames = setOf("Bills", "Subscriptions")

    fun isBuiltIn(name: String): Boolean = name in builtInNames

    // otherNames = every other category's name, to stop two categories having the same name
    fun validate(name: String, budgetText: String, otherNames: List<String>): CategoryErrors {
        val cents = ExpenseValidator.parseAmountToCents(budgetText)
        val nameTaken = otherNames.any { it.equals(name.trim(), ignoreCase = true) }
        return CategoryErrors(
            name = when {
                name.isBlank() -> "Enter a name"
                nameTaken -> "There's already a category called this"
                else -> null
            },
            budget = when {
                budgetText.isBlank() -> "Enter a budget (0 is fine)"
                cents == null -> "Enter a number, like 250"
                cents < 0 -> "Budget can't be negative"
                else -> null
            }
        )
    }
}