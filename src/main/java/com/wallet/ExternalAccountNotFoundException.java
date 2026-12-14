package com.wallet;

public class ExternalAccountNotFoundException
        extends RuntimeException {

    public ExternalAccountNotFoundException(String message) {
        super(message);
    }
}