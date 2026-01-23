package io.github.areebgillani.db.oracle;

import io.github.areebgillani.db.utils.AbstractSQLConnection;
import io.vertx.core.json.JsonObject;
import io.vertx.oracleclient.OracleConnectOptions;

/**
 * Oracle database connection implementation.
 */
public class OracleConnection extends AbstractSQLConnection<OracleConnectOptions> {

    public OracleConnection(JsonObject config) {
        super(config);
    }

    @Override
    protected OracleConnectOptions getConnectionOption() {
        if (this.connectionOptions != null) {
            return this.connectionOptions;
        }
        return new OracleConnectOptions()
                .setPort(config.DB_PORT)
                .setHost(config.DB_HOST)
                .setDatabase(config.DB_NAME)
                .setUser(config.DB_USERNAME)
                .setPassword(config.DB_PASSWORD);
    }

    /**
     * Creates a new OracleConnection instance.
     * Note: Each call creates a new connection - use ConnectionManager for pooled connections.
     */
    public static OracleConnection getInstance(JsonObject config) {
        return new OracleConnection(config);
    }
}
