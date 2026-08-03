package io.github.areebgillani.db.db2;

import io.github.areebgillani.db.utils.AbstractSQLConnection;
import io.vertx.core.json.JsonObject;
import io.vertx.db2client.DB2ConnectOptions;

/**
 * DB2 database connection implementation.
 * DB2ConnectOptions extends the same SqlConnectOptions as the other relational
 * clients, so DB2 plugs straight into the existing AbstractSQLConnection /
 * CrudRepository stack — no separate class hierarchy needed, unlike MongoDB
 * or Cassandra.
 */
public class DB2Connection extends AbstractSQLConnection<DB2ConnectOptions> {

    public DB2Connection(JsonObject config) {
        super(config);
    }

    @Override
    protected DB2ConnectOptions getConnectionOption() {
        if (this.connectionOptions != null) {
            return this.connectionOptions;
        }
        return new DB2ConnectOptions()
                .setPort(config.DB_PORT)
                .setHost(config.DB_HOST)
                .setDatabase(config.DB_NAME)
                .setUser(config.DB_USERNAME)
                .setPassword(config.DB_PASSWORD);
    }

    /**
     * Creates a new DB2Connection instance.
     * Note: Each call creates a new connection - use ConnectionManager for pooled connections.
     */
    public static DB2Connection getInstance(JsonObject config) {
        return new DB2Connection(config);
    }
}
