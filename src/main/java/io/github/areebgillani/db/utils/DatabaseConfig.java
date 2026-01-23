package io.github.areebgillani.db.utils;

import io.github.areebgillani.db.boost.DatabaseType;
import io.vertx.core.json.JsonObject;
import lombok.Data;

/**
 * Database configuration holder. Each connection has its own config instance.
 * This is NOT a singleton - each database connection gets its own configuration.
 */
@Data
public class DatabaseConfig {
    public final int DB_PORT;
    public final int DB_POOL_SIZE;
    public final String DB_HOST;
    public final String DB_USERNAME;
    public final String DB_PASSWORD;
    public final String DB_NAME;
    public final DatabaseType DB_TYPE;
    public final int DB_RETRY_COUNT;
    public final int DB_RETRY_INTERVAL;

    /**
     * Creates a new DatabaseConfig from the provided JSON configuration.
     * @param config JSON object containing database connection parameters
     * @return new DatabaseConfig instance
     */
    public static DatabaseConfig fromConfig(JsonObject config) {
        return new DatabaseConfig(config);
    }

    private DatabaseConfig(JsonObject config) {
        if (config == null) {
            throw new IllegalArgumentException("Database configuration cannot be null");
        }
        DB_PORT = config.getInteger("dbPort", 3306);
        DB_HOST = config.getString("dbHost", "localhost");
        DB_NAME = config.getString("dbName");
        DB_USERNAME = config.getString("dbUsername");
        DB_PASSWORD = config.getString("dbPassword");
        DB_POOL_SIZE = config.getInteger("dbConnectionPoolSize", 10);
        DB_TYPE = DatabaseType.valueOf(config.getString("dbType", "MYSQL"));
        DB_RETRY_COUNT = config.getInteger("dbRetryCount", 3);
        DB_RETRY_INTERVAL = config.getInteger("dbRetryInterval", 1000);

        // Validate required fields
        if (DB_NAME == null || DB_NAME.isEmpty()) {
            throw new IllegalArgumentException("Database name (dbName) is required");
        }
        if (DB_USERNAME == null) {
            throw new IllegalArgumentException("Database username (dbUsername) is required");
        }
    }
}
