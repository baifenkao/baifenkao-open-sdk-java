package com.baifenkao.open.exception;

/** A network, I/O, or JSON processing failure. */
public final class BaifenkaoTransportException extends BaifenkaoException {
    private static final long serialVersionUID = 1L;

    public BaifenkaoTransportException(String message) {
        super(message);
    }

    public BaifenkaoTransportException(String message, Throwable cause) {
        super(message, cause);
    }
}
