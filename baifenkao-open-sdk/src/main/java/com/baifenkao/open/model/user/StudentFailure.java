package com.baifenkao.open.model.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class StudentFailure {
    private final int index;
    private final String externalUserId;
    private final String code;
    private final String message;

    @JsonCreator
    public StudentFailure(@JsonProperty("index") int index,
                          @JsonProperty("externalUserId") String externalUserId,
                          @JsonProperty("code") String code,
                          @JsonProperty("message") String message) {
        this.index = index;
        this.externalUserId = externalUserId;
        this.code = code;
        this.message = message;
    }

    public int getIndex() {
        return index;
    }

    public String getExternalUserId() {
        return externalUserId;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
