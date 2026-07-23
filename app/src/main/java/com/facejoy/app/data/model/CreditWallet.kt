package com.facejoy.app.data.model

data class CreditTransaction(
    val id: String,
    val amount: Int,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class CreditWallet(
    val balance: Int = 30,
    val cap: Int = 50,
    val dripAmount: Int = 20,
    val dripIntervalMillis: Long = 18000000L, // 5 hours
    val lastRefillTimestamp: Long = System.currentTimeMillis(),
    val history: List<CreditTransaction> = listOf(
        CreditTransaction("init", 30, "Welcome Bonus Credits")
    )
) {
    val canClaimDrip: Boolean
        get() = balance < cap && (System.currentTimeMillis() - lastRefillTimestamp >= dripIntervalMillis)

    val millisUntilRefill: Long
        get() {
            val remaining = dripIntervalMillis - (System.currentTimeMillis() - lastRefillTimestamp)
            return if (remaining > 0) remaining else 0L
        }
}
