package ru.kulsinbai.bot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Настройки приложения: clientId, timezone, воронки (pipelineId → название), параметры ClickHouse.
 * Секреты — через переменные окружения или optional application-local.yml (см. application.yml).
 */
@ConfigurationProperties(prefix = "app")
public class ReportAppProperties {

    private String clientId;
    private String timezone = "Asia/Yekaterinburg";
    private Map<String, String> pipelines = new LinkedHashMap<>();
    private ClickHouse clickhouse = new ClickHouse();
    private Long reportChatId;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public Map<String, String> getPipelines() {
        return pipelines;
    }

    public void setPipelines(Map<String, String> pipelines) {
        this.pipelines = pipelines;
    }

    public ClickHouse getClickhouse() {
        return clickhouse;
    }

    public void setClickhouse(ClickHouse clickhouse) {
        this.clickhouse = clickhouse;
    }

    public Long getReportChatId() {
        return reportChatId;
    }

    public void setReportChatId(Long reportChatId) {
        this.reportChatId = reportChatId;
    }

    public static class ClickHouse {
        private String host = "localhost";
        private int port = 8123;
        private String database = "default";
        private String username = "default";
        private String password = "";

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getDatabase() {
            return database;
        }

        public void setDatabase(String database) {
            this.database = database;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
