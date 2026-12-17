package com.titu.job_recommendation.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the application DataSource so Render's DATABASE_URL (postgres:// or
 * postgresql://) works automatically alongside local/test H2 configuration.
 */
@Configuration
public class DatabaseConfig {

    @Bean
    public DataSource dataSource(
            @Value("${DATABASE_URL:}") String databaseUrl,
            @Value("${spring.datasource.url}") String springDatasourceUrl,
            @Value("${spring.datasource.username:sa}") String springUsername,
            @Value("${spring.datasource.password:}") String springPassword) {

        if (databaseUrl != null && !databaseUrl.isBlank()) {
            return buildFromDatabaseUrl(databaseUrl.trim());
        }

        return DataSourceBuilder.create()
                .url(springDatasourceUrl)
                .username(springUsername)
                .password(springPassword)
                .build();
    }

    static DataSource buildFromDatabaseUrl(String rawUrl) {
        if (rawUrl.startsWith("jdbc:")) {
            return DataSourceBuilder.create().url(rawUrl).build();
        }

        String normalized = rawUrl.startsWith("postgres://")
                ? "postgresql://" + rawUrl.substring("postgres://".length())
                : rawUrl;

        URI uri = URI.create(normalized);
        String userInfo = uri.getRawUserInfo();
        String username = "";
        String password = "";
        if (userInfo != null && !userInfo.isBlank()) {
            int colon = userInfo.indexOf(':');
            if (colon >= 0) {
                username = decode(userInfo.substring(0, colon));
                password = decode(userInfo.substring(colon + 1));
            } else {
                username = decode(userInfo);
            }
        }

        StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://")
                .append(uri.getHost());
        if (uri.getPort() > 0) {
            jdbcUrl.append(':').append(uri.getPort());
        }
        jdbcUrl.append(uri.getRawPath());
        if (uri.getRawQuery() != null && !uri.getRawQuery().isBlank()) {
            jdbcUrl.append('?').append(uri.getRawQuery());
        }

        return DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url(jdbcUrl.toString())
                .username(username)
                .password(password)
                .build();
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
