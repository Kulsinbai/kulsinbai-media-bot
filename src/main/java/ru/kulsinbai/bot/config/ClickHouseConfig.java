package ru.kulsinbai.bot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

/**
 * Конфигурация подключения к ClickHouse.
 * URL: jdbc:ch:http://host:port/ для драйвера com.clickhouse.
 */
@Configuration
public class ClickHouseConfig {

    @Bean
    public DataSource clickHouseDataSource(ReportAppProperties app) {
        ReportAppProperties.ClickHouse ch = app.getClickhouse();
        String url = String.format("jdbc:ch:http://%s:%d/%s", ch.getHost(), ch.getPort(), ch.getDatabase());
        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.clickhouse.jdbc.ClickHouseDriver");
        ds.setUrl(url);
        ds.setUsername(ch.getUsername());
        ds.setPassword(ch.getPassword() != null ? ch.getPassword() : "");
        return ds;
    }

    @Bean
    public JdbcTemplate clickHouseJdbcTemplate(DataSource clickHouseDataSource) {
        return new JdbcTemplate(clickHouseDataSource);
    }
}
