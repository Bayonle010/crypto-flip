package com.crypto_flip.wallet.enums;

public enum DisbursementStatus {
    PENDING,        // just created, haven't got 00/09 yet
    PROCESSING,     // provider said 09 or duplicate -> we're polling
    SUCCESS,        // provider said 00 and we have debited wallet
    FAILED          // provider said non-00 or we couldn't debit
}
