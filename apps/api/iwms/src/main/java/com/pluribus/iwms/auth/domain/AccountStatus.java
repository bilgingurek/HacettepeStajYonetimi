package com.pluribus.iwms.auth.domain;

public enum AccountStatus {
    PENDING,   // pre-registered, password never set
    ACTIVE,    // password set, can log in normally
    SUSPENDED  // disabled by admin
}