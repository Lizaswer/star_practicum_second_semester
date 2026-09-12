package com.recruitspeakers.app.domain;

public enum PerformanceStatus {

    PENDING_VERIFICATION("pending_verification"),
    SELF_REPORTED("self_reported"),
    PARSED_UNVERIFIED("parsed_unverified"),
    VERIFIED("verified"),
    REJECTED("rejected");

    private final String value;

    PerformanceStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}