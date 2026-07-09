package com.example.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object ClaimNumberGenerator {
    fun generateClaimNumber(): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val randomPart = UUID.randomUUID().toString().substring(0, 4).uppercase(Locale.getDefault())
        return "CLM-$datePart-$randomPart"
    }
}
