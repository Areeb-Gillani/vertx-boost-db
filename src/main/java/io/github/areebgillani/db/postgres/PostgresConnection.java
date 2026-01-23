package io.github.areebgillani.db.postgres;

import io.github.areebgillani.db.utils.AbstractSQLConnection;
import io.vertx.core.json.JsonObject;
import io.vertx.pgclient.PgConnectOptions;

/**
 * PostgreSQL database connection implementation.
 */
public class PostgresConnection extends AbstractSQLConnection<PgConnectOptions> {

    public PostgresConnection(JsonObject config) {
        super(config);
    }

    @Override
    protected PgConnectOptions getConnectionOption() {
        if (this.connectionOptions != null) {
            return this.connectionOptions;
        }
        return new PgConnectOptions()
                .setPort(config.DB_PORT)
                .setHost(config.DB_HOST)
                .setDatabase(config.DB_NAME)
                .setUser(config.DB_USERNAME)
                .setPassword(config.DB_PASSWORD)
                .setReconnectAttempts(config.DB_RETRY_COUNT)
                .setReconnectInterval(config.DB_RETRY_INTERVAL);
    }

    /**
     * Creates a new PostgresConnection instance.
     * Note: Each call creates a new connection - use ConnectionManager for pooled connections.
     */
    public static PostgresConnection getInstance(JsonObject config) {
        return new PostgresConnection(config);
    }
}
