
package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

public record DatabaseConfig(
        String host,
        int port,
        String databaseName,
        String username,
        String password) {

    private static final String LOCAL_URL =
            "jdbc:mysql://%s:%d/%s?useSSL=false"
            + "&serverTimezone=UTC"
            + "&allowPublicKeyRetrieval=true";

    private static final String REMOTE_URL =
            "jdbc:mysql://%s:%d/%s?sslMode=VERIFY_IDENTITY"
            + "&serverTimezone=UTC"
            + "&connectTimeout=10000"
            + "&socketTimeout=15000";

    public String buildJdbcUrl() {

        boolean local =
                "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host);

        return String.format(
                local ? LOCAL_URL : REMOTE_URL,
                host,
                port,
                databaseName
        );
    }
}
