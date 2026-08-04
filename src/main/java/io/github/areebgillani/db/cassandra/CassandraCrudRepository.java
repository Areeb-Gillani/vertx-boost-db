package io.github.areebgillani.db.cassandra;

import com.datastax.oss.driver.api.core.cql.Row;
import com.datastax.oss.driver.api.core.cql.SimpleStatement;
import io.github.areebgillani.db.boost.ConnectionManager;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.internal.logging.Logger;
import io.vertx.core.internal.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Generic CRUD repository providing common Cassandra operations.
 * All methods return Vert.x Futures for consistent async handling.
 *
 * @param <T> The entity type this repository manages
 */
public class CassandraCrudRepository<T> implements CassandraRepository<T> {

    protected final CassandraConnection databaseConnection;
    private final Logger logger = LoggerFactory.getLogger(CassandraCrudRepository.class);

    public CassandraCrudRepository(String connectionName, JsonObject config) {
        this.databaseConnection = ConnectionManager.getDBConnection(connectionName, config);
    }

    /**
     * Executes a CQL write statement. Cassandra INSERT/UPDATE/DELETE are all
     * upserts by design, so save/update/delete/saveOrUpdate share this one path.
     */
    private Future<Boolean> executeWrite(String query, Object... params) {
        Promise<Boolean> promise = Promise.promise();
        databaseConnection.getClient()
                .execute(SimpleStatement.newInstance(query, params))
                .onSuccess(result -> promise.complete(true))
                .onFailure(err -> {
                    logger.error("Write operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<Boolean> save(String query, Object... params) {
        return executeWrite(query, params);
    }

    @Override
    public Future<Boolean> update(String query, Object... params) {
        return executeWrite(query, params);
    }

    @Override
    public Future<Boolean> delete(String query, Object... params) {
        return executeWrite(query, params);
    }

    @Override
    public Future<Boolean> saveOrUpdate(String query, Object... params) {
        return executeWrite(query, params);
    }

    @Override
    public Future<List<T>> read(String query, Function<Row, T> mapper, Object... params) {
        Promise<List<T>> promise = Promise.promise();
        databaseConnection.getClient()
                .executeWithFullFetch(SimpleStatement.newInstance(query, params))
                .onSuccess(rows -> {
                    try {
                        List<T> list = new ArrayList<>();
                        for (Row row : rows) {
                            list.add(mapper.apply(row));
                        }
                        promise.complete(list);
                    } catch (Exception e) {
                        logger.error("Read result mapping failed: " + e.getMessage(), e);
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
    public Future<List<Row>> readRows(String query, Object... params) {
        Promise<List<Row>> promise = Promise.promise();
        databaseConnection.getClient()
                .executeWithFullFetch(SimpleStatement.newInstance(query, params))
                .onSuccess(promise::complete)
                .onFailure(err -> {
                    logger.error("ReadRows operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<List<JsonObject>> read(String query, Object... params) {
        Promise<List<JsonObject>> promise = Promise.promise();
        databaseConnection.getClient()
                .executeWithFullFetch(SimpleStatement.newInstance(query, params))
                .onSuccess(rows -> {
                    try {
                        List<JsonObject> list = new ArrayList<>();
                        for (Row row : rows) {
                            list.add(rowToJson(row));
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
     * Converts a driver Row to a JsonObject column-by-column. Cassandra's Row has
     * no built-in JSON conversion (unlike io.vertx.sqlclient.Row#toJson), so this
     * walks the column definitions manually.
     */
    private JsonObject rowToJson(Row row) {
        JsonObject json = new JsonObject();
        row.getColumnDefinitions().forEach(definition -> {
            String name = definition.getName().asInternal();
            json.put(name, row.getObject(name));
        });
        return json;
    }

    /**
     * Closes the underlying database connection.
     * @return Future that completes when the connection is closed
     */
    public Future<Void> close() {
        return databaseConnection.close();
    }

    /**
     * Gets the underlying database connection for advanced operations.
     */
    public CassandraConnection getDatabaseConnection() {
        return databaseConnection;
    }
}
