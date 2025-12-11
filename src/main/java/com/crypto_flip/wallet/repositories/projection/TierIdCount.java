package com.crypto_flip.wallet.repositories.projection;

import java.util.UUID;

public interface TierIdCount {
    UUID getTierId();
    Long getCnt();
}
