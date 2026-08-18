package com.nithin.demo.services;

public class AddressLookupException extends RuntimeException {

    public AddressLookupException(String message) {
        super(message);
    }

    public AddressLookupException(String message, Throwable cause) {
        super(message, cause);
    }
}
