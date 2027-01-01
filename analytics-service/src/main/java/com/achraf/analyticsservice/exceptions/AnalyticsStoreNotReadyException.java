package com.achraf.analyticsservice.exceptions;

public class AnalyticsStoreNotReadyException extends RuntimeException {
    public AnalyticsStoreNotReadyException(String message) {
        super(message);
    }
}
