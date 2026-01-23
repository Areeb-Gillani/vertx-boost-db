package io.github.areebgillani.db.mssql;

import io.github.areebgillani.db.utils.AbstractSQLConnection;
import io.vertx.core.json.JsonObject;
import io.vertx.mssqlclient.MSSQLConnectOptions;

/**
 * Microsoft SQL Server database connection implementation.
 */
public class MSSQLConnection extends AbstractSQLConnection<MSSQLConnectOptions> {

    public MSSQLConnection(JsonObject config) {
        super(config);
    }

    @Override
    protected MSSQLConnectOptions getConnectionOption() {
        if (this.connectionOptions != null) {
            return this.connectionOptions;
        }
        return new MSSQLConnectOptions()
                .setPort(config.DB_PORT)
                .setHost(config.DB_HOST)
                .setDatabase(config.DB_NAME)
                .setUser(config.DB_USERNAME)
                .setPassword(config.DB_PASSWORD)
                .setReconnectAttempts(config.DB_RETRY_COUNT)
                .setReconnectInterval(config.DB_RETRY_INTERVAL);
    }

    /**
     * Creates a new MSSQLConnection instance.
     * Note: Each call creates a new connection - use ConnectionManager for pooled connections.
     */
    public static MSSQLConnection getInstance(JsonObject config) {
        return new MSSQLConnection(config);
    }
}
