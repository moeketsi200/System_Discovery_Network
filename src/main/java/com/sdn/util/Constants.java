package com.sdn.util;

public final class Constants {

    private Constants() {}

    // Security roles
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_DEVELOPER = "ROLE_DEVELOPER";

    // System Status
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_ERROR = "ERROR";

    // Integration Request Status
    public static final String REQ_PENDING = "PENDING";
    public static final String REQ_APPROVED = "APPROVED";
    public static final String REQ_REJECTED = "REJECTED";

    // Monitoring Check Status
    public static final String CHECK_SUCCESS = "SUCCESS";
    public static final String CHECK_FAILURE = "FAILURE";

    // WebSocket topics
    public static final String TOPIC_NOTIFICATIONS = "/topic/notifications";
    public static final String TOPIC_DISCOVERY = "/topic/discovery";
    public static final String TOPIC_MONITORING = "/topic/monitoring";
}
