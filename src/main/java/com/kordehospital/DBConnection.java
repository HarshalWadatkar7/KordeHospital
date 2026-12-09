package com.kordehospital;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static String envOrDefault(String key, String defaultValue) {
        String val = System.getenv(key);
        if (val == null || val.trim().isEmpty()) {
            val = System.getProperty(key);
        }
        return (val != null && !val.trim().isEmpty()) ? val.trim() : defaultValue;
    }

    private static String buildJdbcUrl() {
        String explicitUrl = envOrDefault("DB_URL", null);
        if (explicitUrl != null) {
            return explicitUrl;
        }

        String host = envOrDefault("DB_HOST", "localhost");
        String port = envOrDefault("DB_PORT", "3306");
        String dbName = envOrDefault("DB_NAME", "kordehospital");

        boolean isLocal = "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host);
        String sslEnv = envOrDefault("DB_SSL", isLocal ? "false" : "true");
        boolean useSsl = "true".equalsIgnoreCase(sslEnv);

        if (useSsl) {
            // Cloud MySQL / TiDB Cloud SSL configuration
            return "jdbc:mysql://" + host + ":" + port + "/" + dbName
                    + "?useSSL=true&requireSSL=true&verifyServerCertificate=true"
                    + "&enabledTLSProtocols=TLSv1.2,TLSv1.3"
                    + "&useUnicode=true&characterEncoding=UTF-8"
                    + "&serverTimezone=Asia/Kolkata";
        }

        // Local XAMPP / non-SSL configuration
        return "jdbc:mysql://" + host + ":" + port + "/" + dbName
                + "?useSSL=false&allowPublicKeyRetrieval=true&useServerPrepStmts=false"
                + "&useUnicode=true&characterEncoding=UTF-8";
    }

    public static Connection getConnection() {

        Connection con = null;

        try {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ignored) {
                Class.forName("com.mysql.jdbc.Driver");
            }

            String url = buildJdbcUrl();
            String user = envOrDefault("DB_USER", "root");
            String password = envOrDefault("DB_PASS", "");

            con = DriverManager.getConnection(url, user, password);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return con;
    }
}
