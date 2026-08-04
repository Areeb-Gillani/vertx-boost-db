package io.github.areebgillani.db.mongo;

import io.github.areebgillani.db.boost.ConnectionManager;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.internal.logging.Logger;
import io.vertx.core.internal.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.mongo.MongoClient;
import io.vertx.ext.mongo.UpdateOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic CRUD repository providing common MongoDB operations.
 * All methods return Vert.x Futures for consistent async handling.
 *
 * @param <T> The entity type this repository manages
 */
public class MongoCrudRepository<T> implements MongoRepository<T> {

    protected final MongoConnection databaseConnection;
    private final Logger logger = LoggerFactory.getLogger(MongoCrudRepository.class);

    public MongoCrudRepository(String connectionName, JsonObject config) {
        this.databaseConnection = ConnectionManager.getDBConnection(connectionName, config);
    }

    @Override
    public Future<Boolean> save(T obj, String collection) {
        Promise<Boolean> promise = Promise.promise();
        databaseConnection.getClient()
                .save(collection, JsonObject.mapFrom(obj))
                .onSuccess(id -> promise.complete(true))
                .onFailure(err -> {
                    logger.error("Save operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<Boolean> update(JsonObject query, JsonObject update, String collection) {
        Promise<Boolean> promise = Promise.promise();
        databaseConnection.getClient()
                .updateCollection(collection, query, update)
                .onSuccess(result -> promise.complete(true))
                .onFailure(err -> {
                    logger.error("Update operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<Boolean> delete(JsonObject query, String collection) {
        Promise<Boolean> promise = Promise.promise();
        databaseConnection.getClient()
                .removeDocuments(collection, query)
                .onSuccess(result -> promise.complete(true))
                .onFailure(err -> {
                    logger.error("Delete operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<List<T>> read(JsonObject query, String collection, Class<T> type) {
        Promise<List<T>> promise = Promise.promise();
        databaseConnection.getClient()
                .find(collection, query != null ? query : new JsonObject())
                .onSuccess(documents -> {
                    try {
                        List<T> list = new ArrayList<>();
                        for (JsonObject document : documents) {
                            list.add(document.mapTo(type));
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
    public Future<Boolean> saveOrUpdate(JsonObject query, JsonObject update, String collection) {
        Promise<Boolean> promise = Promise.promise();
        MongoClient client = databaseConnection.getClient();
        client.updateCollectionWithOptions(collection, query, update, new UpdateOptions().setUpsert(true))
                .onSuccess(result -> promise.complete(true))
                .onFailure(err -> {
                    logger.error("SaveOrUpdate operation failed: " + err.getMessage(), err);
                    promise.fail(err);
                });
        return promise.future();
    }

    @Override
    public Future<List<JsonObject>> read(JsonObject query, String collection) {
        Promise<List<JsonObject>> promise = Promise.promise();
        databaseConnection.getClient()
                .find(collection, query != null ? query : new JsonObject())
                .onSuccess(promise::complete)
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
        return databaseConnection.close();
    }

    /**
     * Gets the underlying database connection for advanced operations.
     */
    public MongoConnection getDatabaseConnection() {
        return databaseConnection;
    }
}
