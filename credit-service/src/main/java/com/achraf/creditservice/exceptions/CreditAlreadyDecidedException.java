package com.achraf.creditservice.exceptions;

public class CreditAlreadyDecidedException extends RuntimeException {
    public CreditAlreadyDecidedException(String message) {
        super(message);
    }
}