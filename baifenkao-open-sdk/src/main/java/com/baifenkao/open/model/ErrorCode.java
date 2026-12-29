package com.baifenkao.open.model;

/** Business codes returned by the Open Platform. */
public final class ErrorCode {
    public static final String OK = "OK";
    public static final String INVALID_ARGUMENT = "INVALID_ARGUMENT";
    public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String UNAUTHENTICATED = "UNAUTHENTICATED";
    public static final String ACCESS_DENIED = "ACCESS_DENIED";
    public static final String RATE_LIMIT_EXCEEDED = "RATE_LIMIT_EXCEEDED";
    public static final String DUPLICATE_EXTERNAL_ID_IN_BATCH = "DUPLICATE_EXTERNAL_ID_IN_BATCH";
    public static final String USER_NOT_FOUND = "USER_NOT_FOUND";
    public static final String USER_INACTIVE = "USER_INACTIVE";
    public static final String USER_HAS_TAKING_EXAM = "USER_HAS_TAKING_EXAM";
    public static final String USER_IN_USE = "USER_IN_USE";
    public static final String DEPARTMENT_NOT_FOUND = "DEPARTMENT_NOT_FOUND";
    public static final String PARENT_DEPARTMENT_NOT_FOUND = "PARENT_DEPARTMENT_NOT_FOUND";
    public static final String INVALID_DEPARTMENT_PARENT = "INVALID_DEPARTMENT_PARENT";
    public static final String DEPARTMENT_NOT_EMPTY = "DEPARTMENT_NOT_EMPTY";
    public static final String DEPARTMENT_IN_USE = "DEPARTMENT_IN_USE";
    public static final String MOBILE_NUMBER_ALREADY_EXISTS = "MOBILE_NUMBER_ALREADY_EXISTS";
    public static final String USER_PENDING_APPROVAL = "USER_PENDING_APPROVAL";
    public static final String CONCURRENT_MODIFICATION = "CONCURRENT_MODIFICATION";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    private ErrorCode() {
    }
}
