package com.example.receipted.logic

import java.time.LocalDate

enum class WarrantyStatus(val label: String) {
    Ok("OK"),
    EndingSoon("Ending soon"),
    Expired("Expired")
}

object StatusCalculator {

    // Expired if the date has passed, Ending soon if it's within 30 days, otherwise OK
    fun warrantyStatus(endDate: LocalDate, today: LocalDate): WarrantyStatus {
        if (endDate.isBefore(today)) return WarrantyStatus.Expired
        if (endDate.isAfter(today.plusDays(30))) return WarrantyStatus.Ok
        return WarrantyStatus.EndingSoon
    }
}