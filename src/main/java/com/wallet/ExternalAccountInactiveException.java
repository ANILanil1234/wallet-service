package com.wallet;

public class ExternalAccountInactiveException
        extends RuntimeException {

    public ExternalAccountInactiveException(String message) {
        super(message);
    }
}