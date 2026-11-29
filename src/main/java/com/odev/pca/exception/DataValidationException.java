package com.odev.pca.exception;

/** Veri doğrulama kurallarından biri ihlal edildiğinde fırlatılır. */
public class DataValidationException extends RuntimeException {
    public DataValidationException(String message) {
        super(message);
    }
}
