package io.github.areebgillani.db.utils;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;
import io.vertx.sqlclient.SqlConnectOptions;

/**
 * Abstract base class for SQL database connections.
 * Manages connection pooling and provides lifecycle management.
 */
public abstract class AbstractSQLConnection<T extends SqlConnectOptions> implements DBConnection<T, Pool>, DatabaseConnection {
    protected final DatabaseConfig config;
    protected final Vertx vertx;
    protected final PoolOptions poolOptions;
    private Pool client;
    protected T connectionOptions;

    public AbstractSQLConnection(JsonObject config) {
        if (config == null) {
            throw new IllegalArgumentException("Configuration cannot be null");
        }
        this.vertx = Vertx.currentContext() != null ? Vertx.currentContext().owner() : Vertx.vertx();
        this.config = DatabaseConfig.fromConfig(config);
        this.poolOptions = getPoolOptions(this.config.DB_POOL_SIZE);
        this.connectionOptions = getConnectionOption();
        this.client = getDBPool();
    }

    @Override
    public Pool getDBPool() {
        if (this.client == null) {
            this.client = Pool.pool(vertx, getConnectionOption(), poolOptions);
        }
        return this.client;
    }

    @Override
    public PoolOptions getPoolOptions(int poolSize) {
        return this.poolOptions == null ? new PoolOptions().setMaxSize(poolSize) : poolOptions;
    }

    /**
     * Returns the database-specific connection options.
     * Subclasses must implement this to provide their connection configuration.
     */
    protected abstract T getConnectionOption();

    /**
     * Gets the SQL client pool for executing queries.
     */
    public Pool getClient() {
        return client;
    }

    /**
     * Closes the connection pool and releases all resources.
     * @return Future that completes when the pool is closed
     */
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
}
