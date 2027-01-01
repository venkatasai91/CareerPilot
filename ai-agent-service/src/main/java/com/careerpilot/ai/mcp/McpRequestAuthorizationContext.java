package com.careerpilot.ai.mcp;

public class McpRequestAuthorizationContext {

    private static final ThreadLocal<String> AUTHORIZATION =
            new ThreadLocal<>();

    public static void setAuthorization(String authorization) {
        AUTHORIZATION.set(authorization);
    }

    public static String getAuthorization() {
        return AUTHORIZATION.get();
    }

    public static void clear() {
        AUTHORIZATION.remove();
    }
}