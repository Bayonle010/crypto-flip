package com.crypto_flip.role;

import lombok.Getter;

@Getter
public enum RoleType {
    USER("ROLE_USER"),
    ADMIN("ROLE_ADMIN"),
    SUPPORT("ROLE_SUPPORT"),
    CONTENT_WRITER("ROLE_CONTENT_WRITER"),
    FINANCE_OFFICE("ROLE_FINANCE_OFFICER"),
    HOC("ROLE_HOC"),
    SUPER_ADMIN("ROLE_SUPER_ADMIN");


    private final String authority;
    RoleType(String authority) { this.authority = authority; }

}