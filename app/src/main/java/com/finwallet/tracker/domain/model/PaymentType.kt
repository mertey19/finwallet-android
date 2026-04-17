package com.finwallet.tracker.domain.model

enum class PaymentType(val storageKey: String) {
    CASH("CASH"),
    CARD("CARD"),
    DIGITAL_WALLET("DIGITAL_WALLET"),
    BANK_TRANSFER("BANK_TRANSFER"),
    OTHER("OTHER");

    companion object {
        fun fromStorage(key: String): PaymentType =
            entries.find { it.storageKey == key } ?: OTHER
    }
}
