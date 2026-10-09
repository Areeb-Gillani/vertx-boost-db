package io.github.areebgillani.db.boost;


import io.github.areebgillani.db.utils.AbstractSQLConnection;
import io.github.areebgillani.db.utils.Repository;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.internal.logging.Logger;
import io.vertx.core.internal.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.SqlClient;
import io.vertx.sqlclient.SqlConnection;
import io.vertx.sqlclient.templates.RowMapper;
import io.vertx.sqlclient.templates.SqlTemplate;
import io.vertx.sqlclient.templates.TupleMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Generic CRUD repository providing common database operations.
 * All methods return Vert.x Futures for consistent async handling.
 *
 * @param <T> The entity type this repository manages
 */
public class CrudRepository<T> implements Repository<T> {

    protected final AbstractSQLConnection<?> databaseConnection;
    /** The transaction's connection for a view made by {@link #withTransaction}; null otherwise. */
    private final SqlConnection transactionConnection;
    private final Logger logger = LoggerFactory.getLogger(CrudRepository.class);

    public CrudRepository(String connectionName, JsonObject config) {
        this.databaseConnection = ConnectionManager.getDBConnection(connectionName, config);
        this.transactionConnection = null;
    }

    /** A view of {@code parent} whose operations run on {@code connection} (see withTransaction). */
    protected CrudRepository(CrudRepository<T> parent, SqlConnection connection) {
        this.databaseConnection = parent.databaseConnection;
        this.transactionConnection = connection;
    }

    public <R> Future<R> withTransaction(Function<CrudRepository<T>, Future<R>> work) {
        if (transactionConnection != null) {
            // Already inside a transaction: join it, so nested helpers can call withTransaction safely.
            return invoke(work, this);
        }
        return databaseConnection.getClient()
                .withTransaction(connection -> invoke(work, new CrudRepository<>(this, connection)));
    }

    private static <T, R> Future<R> invoke(Function<CrudRepository<T>, Future<R>> work, CrudRepository<T> repository) {
        try {
            Future<R> result = work.apply(repository);
            return result != null ? result : Future.failedFuture(
                    new IllegalStateException("withTransaction: the work function returned null instead of a Future"));
        } catch (Throwable e) {
            return Future.failedFuture(e);
        }
    }

    /** Whether this repository is a view bound to an open transaction. */
    public boolean inTransaction() {
        return transactionConnection != null;
    }

    public SqlClient getSqlClient() {
        return transactionConnection != null ? transactionConnection : databaseConnection.getClient();
    }

    @Override
    public Future<Boolean> save(T obj, String query, TupleMapper<T> mapper) {
        Promise<Boolean> promise = Promise.promise();
        SqlTemplate
                .forUpdate(getSqlClient(), query)
                .mapFrom(mapper)
                .execute(obj)
                .onSuccess(result -> promise.complete(true))
                .onFailure(err -> {
                    logger.error("Save operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<Boolean> update(T obj, String query, TupleMapper<T> mapper) {
        return save(obj, query, mapper);
    }

    @Override
    public Future<Boolean> delete(T obj, String query, TupleMapper<T> mapper) {
        return save(obj, query, mapper);
    }

    @Override
    public Future<List<T>> read(String query, RowMapper<T> mapper, Map<String, Object> params) {
        Promise<List<T>> promise = Promise.promise();
        SqlTemplate.forQuery(getSqlClient(), query)
                .mapTo(mapper)
                .execute(params != null ? params : new HashMap<>())
                .onSuccess(result -> {
                    try {
                        List<T> list = new ArrayList<>();
                        for (T t : result) {
                            list.add(t);
                        }
                        promise.complete(list);
                    } catch (Exception e) {
                        logger.error("Read result processing failed: " + e.getMessage(), e);
                        promise.fail(e);
                    }
                })
                .onFailure(err -> {
                    logger.error("Read operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<Boolean> saveOrUpdate(String query, HashMap<String, Object> hashMap) {
        Promise<Boolean> promise = Promise.promise();
        SqlTemplate
                .forUpdate(getSqlClient(), query)
                .execute(hashMap)
                .onSuccess(result -> promise.complete(true))
                .onFailure(err -> {
                    logger.error("SaveOrUpdate operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<List<Row>> readRows(String query, Map<String, Object> params) {
        Promise<List<Row>> promise = Promise.promise();
        SqlTemplate
                .forQuery(getSqlClient(), query)
                .execute(params != null ? params : new HashMap<>())
                .onSuccess(result -> {
                    try {
                        List<Row> list = new ArrayList<>();
                        for (Row row : result) {
                            list.add(row);
                        }
                        promise.complete(list);
                    } catch (Exception e) {
                        logger.error("ReadRows result processing failed: " + e.getMessage(), e);
                        promise.fail(e);
                    }
                })
                .onFailure(err -> {
                    logger.error("ReadRows operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<List<JsonObject>> read(String query, Map<String, Object> params) {
        Promise<List<JsonObject>> promise = Promise.promise();
        SqlTemplate
                .forQuery(getSqlClient(), query)
                .execute(params != null ? params : new HashMap<>())
                .onSuccess(result -> {
                    try {
                        List<JsonObject> list = new ArrayList<>();
                        for (Row row : result) {
                            list.add(row.toJson());
                        }
                        promise.complete(list);
                    } catch (Exception e) {
                        logger.error("Read (JsonObject) result processing failed: " + e.getMessage(), e);
                        promise.fail(e);
                    }
                })
                .onFailure(err -> {
                    logger.error("Read (JsonObject) operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    /**
     * Closes the underlying database connection.
     * @return Future that completes when the connection is closed
     */
    public Future<Void> close() {
        if (transactionConnection != null) {
            // A transaction view shares the pool with its parent; closing it here would close the pool.
            return Future.failedFuture(new IllegalStateException(
                    "close() called on a transaction view; close the repository that opened the transaction"));
        }
        return databaseConnection.close();
    }

    /**
     * Gets the underlying database connection for advanced operations.
     */
    public AbstractSQLConnection<?> getDatabaseConnection() {
        return databaseConnection;
    }
}
