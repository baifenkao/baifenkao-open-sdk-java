package com.baifenkao.open.exception;

/** An unsuccessful response from the Open Platform. */
public final class BaifenkaoApiException extends BaifenkaoException {
    private static final long serialVersionUID = 1L;

    private final int httpStatus;
    private final String code;
    private final String traceId;

    public BaifenkaoApiException(int httpStatus, String code, String message, String traceId) {
        super(message);
        this.httpStatus = httpStatus;
        this.code = code;
        this.traceId = traceId;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getTraceId() {
        return traceId;
    }

    @Override
    public String toString() {
        return super.toString() + "{httpStatus=" + httpStatus + ", code=" + code + ", traceId=" + traceId + '}';
    }
}
