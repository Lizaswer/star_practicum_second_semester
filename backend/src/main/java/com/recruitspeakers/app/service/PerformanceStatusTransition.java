package com.recruitspeakers.app.service;
import com.recruitspeakers.app.domain.PerformanceStatus;
public final class PerformanceStatusTransition {
    private PerformanceStatusTransition() {}
    public static boolean isAllowed(PerformanceStatus from, PerformanceStatus to) {
        if (from == null || to == null) return false;
        return switch (from) {
            case PENDING_VERIFICATION, SELF_REPORTED, PARSED_UNVERIFIED ->
                to == PerformanceStatus.VERIFIED || to == PerformanceStatus.REJECTED;
            case VERIFIED, REJECTED -> false;
        };
    }
    public static PerformanceStatus parse(String value) {
        for (PerformanceStatus status : PerformanceStatus.values()) {
            if (status.getValue().equals(value)) return status;
        }
        throw new IllegalArgumentException("Unknown performance status: " + value);
    }
    public static boolean isPending(String value) {
        return isAllowed(parse(value), PerformanceStatus.VERIFIED);
    }
    public static void require(String from, String to) {
        if (!isAllowed(parse(from), parse(to)))
            throw new com.recruitspeakers.app.error.ConflictException("Status transition is not allowed: " + from + " -> " + to);
    }
}
