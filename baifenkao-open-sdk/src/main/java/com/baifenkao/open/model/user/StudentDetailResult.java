package com.baifenkao.open.model.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class StudentDetailResult {
    private final Student user;

    @JsonCreator
    public StudentDetailResult(@JsonProperty("user") Student user) {
        this.user = user;
    }

    public Student getUser() {
        return user;
    }
}
