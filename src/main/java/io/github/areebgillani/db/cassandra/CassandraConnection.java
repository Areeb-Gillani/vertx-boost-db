package io.github.areebgillani.db.cassandra;

import io.github.areebgillani.db.utils.DatabaseConfig;
import io.github.areebgillani.db.utils.DatabaseConnection;
import io.vertx.cassandra.CassandraClient;
import io.vertx.cassandra.CassandraClientOptions;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;

/**
 * Cassandra connection wrapper. Cassandra has its own client family entirely
 * separate from io.vertx.sqlclient (its own options, its own Row type from the
 * DataStax driver, no Pool/SqlConnectOptions/SqlTemplate), so — like MongoDB —
 * this is a standalone class rather than an AbstractSQLConnection subclass.
 * {@code DB_NAME} is reused as the keyspace, and there is no pool-size setting:
 * the DataStax driver manages its own per-node connection pooling internally.
 */
public class CassandraConnection implements DatabaseConnection {
    private final DatabaseConfig config;
    private final Vertx vertx;
    private CassandraClient client;

    public CassandraConnection(JsonObject config) {
        if (config == null) {
            throw new IllegalArgumentException("Configuration cannot be null");
        }
        this.vertx = Vertx.currentContext() != null ? Vertx.currentContext().owner() : Vertx.vertx();
        this.config = DatabaseConfig.fromConfig(config);
        this.client = getClient();
    }

    /**
     * Gets the Cassandra client for executing CQL statements.
     */
    public CassandraClient getClient() {
        if (this.client == null) {
            CassandraClientOptions options = new CassandraClientOptions()
                    .addContactPoint(config.DB_HOST, config.DB_PORT)
                    .setKeyspace(config.DB_NAME);
            if (config.DB_USERNAME != null) {
                options.setUsername(config.DB_USERNAME);
            }
            if (config.DB_PASSWORD != null) {
                options.setPassword(config.DB_PASSWORD);
            }
            this.client = CassandraClient.create(vertx, options);
        }
        return this.client;
    }

    /**
     * Closes the underlying Cassandra client and releases all resources.
     * @return Future that completes when the client is closed
     */
    @Override
    public Future<Void> close() {
        if (client != null) {
            return client.close();
        }
        return Future.succeededFuture();
    }

    /**
     * Gets the underlying database configuration.
     */
    public DatabaseConfig getConfig() {
        return config;
    }

    public static CassandraConnection getInstance(JsonObject config) {
        return new CassandraConnection(config);
    }
}
