package io.github.areebgillani.db.mysql;

import io.github.areebgillani.db.utils.AbstractSQLConnection;
import io.vertx.core.json.JsonObject;
import io.vertx.mysqlclient.MySQLConnectOptions;

/**
 * MySQL database connection implementation.
 */
public class MySQLConnection extends AbstractSQLConnection<MySQLConnectOptions> {

    public MySQLConnection(JsonObject config) {
        super(config);
    }

    @Override
    protected MySQLConnectOptions getConnectionOption() {
        if (this.connectionOptions != null) {
            return this.connectionOptions;
        }
        return new MySQLConnectOptions()
                .setPort(config.DB_PORT)
                .setHost(config.DB_HOST)
                .setDatabase(config.DB_NAME)
                .setUser(config.DB_USERNAME)
                .setPassword(config.DB_PASSWORD)
                .setReconnectAttempts(config.DB_RETRY_COUNT)
                .setReconnectInterval(config.DB_RETRY_INTERVAL);
    }

    /**
     * Creates a new MySQLConnection instance.
     * Note: Each call creates a new connection - use ConnectionManager for pooled connections.
     */
    public static MySQLConnection getInstance(JsonObject config) {
        return new MySQLConnection(config);
    }
}
