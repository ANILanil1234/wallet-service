package com.wallet;

public class WalletInactiveException extends RuntimeException{

    public WalletInactiveException(String message) {
        super(message);
    }
    
}
