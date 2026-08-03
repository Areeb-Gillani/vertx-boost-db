package io.github.areebgillani.db.mongo;

import io.github.areebgillani.db.utils.DatabaseConfig;
import io.github.areebgillani.db.utils.DatabaseConnection;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.mongo.MongoClient;

/**
 * MongoDB connection wrapper. Unlike the relational connections there is only one
 * MongoDB driver to support, so this is a single concrete class rather than an
 * abstract base with per-vendor subclasses.
 */
public class MongoConnection implements DatabaseConnection {
    private final DatabaseConfig config;
    private final Vertx vertx;
    private MongoClient client;

    public MongoConnection(JsonObject config) {
        if (config == null) {
            throw new IllegalArgumentException("Configuration cannot be null");
        }
        this.vertx = Vertx.currentContext() != null ? Vertx.currentContext().owner() : Vertx.vertx();
        this.config = DatabaseConfig.fromConfig(config);
        this.client = getClient();
    }

    /**
     * Gets the Mongo client for executing operations.
     */
    public MongoClient getClient() {
        if (this.client == null) {
            this.client = MongoClient.create(vertx, buildClientConfig());
        }
        return this.client;
    }

    private JsonObject buildClientConfig() {
        JsonObject clientConfig = new JsonObject()
                .put("host", config.DB_HOST)
                .put("port", config.DB_PORT)
                .put("db_name", config.DB_NAME)
                .put("maxPoolSize", config.DB_POOL_SIZE);
        if (config.DB_USERNAME != null) {
            clientConfig.put("username", config.DB_USERNAME);
        }
        if (config.DB_PASSWORD != null) {
            clientConfig.put("password", config.DB_PASSWORD);
        }
        return clientConfig;
    }

    /**
     * Closes the underlying Mongo client and releases all resources.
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

    public static MongoConnection getInstance(JsonObject config) {
        return new MongoConnection(config);
    }
}
