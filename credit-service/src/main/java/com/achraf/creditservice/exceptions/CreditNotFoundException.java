package com.achraf.creditservice.exceptions;

public class CreditNotFoundException extends RuntimeException {
    public CreditNotFoundException (String message){
        super(message);
    }
}
