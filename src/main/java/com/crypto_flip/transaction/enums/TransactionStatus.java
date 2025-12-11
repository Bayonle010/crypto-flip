package com.crypto_flip.transaction.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum TransactionStatus {

    IN_PROGRESS("In Progress"), SUCCESSFUL("Completed"), FAILED("Failed");

    private final String description;

    TransactionStatus(String description) {
        this.description = description;
    }

    public static TransactionStatus fromString(String value){
        if (value == null || value.equalsIgnoreCase("all")) return null;

        for (TransactionStatus status : TransactionStatus.values()) {
            if (status.name().equalsIgnoreCase(value.trim())) {
                return status;
            }
        }

        throw new IllegalArgumentException("Invalid category: " + value +
                ". Valid values are: " + Arrays.toString(TransactionStatus.values()));


    }

}
