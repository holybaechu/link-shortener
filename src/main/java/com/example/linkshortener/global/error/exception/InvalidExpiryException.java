package com.example.linkshortener.global.error.exception;

@SuppressWarnings("serial")
public class InvalidExpiryException extends RuntimeException {
	public InvalidExpiryException(String message) {
        super(message);
    }
}
