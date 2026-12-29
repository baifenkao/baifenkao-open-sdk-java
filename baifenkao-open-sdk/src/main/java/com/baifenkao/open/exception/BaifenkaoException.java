package com.baifenkao.open.exception;

/** Base exception for SDK failures. */
public class BaifenkaoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public BaifenkaoException(String message) {
        super(message);
    }

    protected BaifenkaoException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String toString() {
        return getClass().getName();
    }
}
