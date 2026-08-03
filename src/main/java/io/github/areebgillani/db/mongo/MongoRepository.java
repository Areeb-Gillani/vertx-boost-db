package io.github.areebgillani.db.mongo;

import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.List;

/**
 * Repository interface defining standard CRUD operations for MongoDB.
 * Mirrors the verbs of {@link io.github.areebgillani.db.utils.Repository} so the
 * two feel like one vocabulary, but the parameters are MongoDB-native: a JsonObject
 * query/update instead of a SQL string, and a collection name instead of a query
 * template. There is no SQL {@code TupleMapper}/{@code RowMapper} equivalent here —
 * MongoDB already speaks JSON, so entity mapping is a plain {@code JsonObject.mapTo}.
 * All methods return Vert.x Futures for consistent async handling.
 *
 * @param <T> The entity type this repository manages
 */
public interface MongoRepository<T> {

    /**
     * Saves (inserts, or replaces if a matching {@code _id} exists) an entity.
     * @param obj The entity to save
     * @param collection The target collection name
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> save(T obj, String collection);

    /**
     * Updates documents matching the query with the given update document.
     * @param query Filter selecting the documents to update
     * @param update Mongo update document (e.g. {"$set": {...}})
     * @param collection The target collection name
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> update(JsonObject query, JsonObject update, String collection);

    /**
     * Deletes documents matching the query.
     * @param query Filter selecting the documents to delete
     * @param collection The target collection name
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> delete(JsonObject query, String collection);

    /**
     * Reads documents matching the query, mapped to entities.
     * @param query Filter selecting the documents to read
     * @param collection The target collection name
     * @param type The entity class to map each document to
     * @return Future containing list of entities, fails on error
     */
    Future<List<T>> read(JsonObject query, String collection, Class<T> type);

    /**
     * Upserts: applies the update to documents matching the query, inserting a new
     * document from the query + update if none match.
     * @param query Filter selecting the document to update
     * @param update Mongo update document (e.g. {"$set": {...}})
     * @param collection The target collection name
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> saveOrUpdate(JsonObject query, JsonObject update, String collection);

    /**
     * Reads documents matching the query as raw JsonObjects (no entity mapping).
     * @param query Filter selecting the documents to read
     * @param collection The target collection name
     * @return Future containing list of JsonObjects, fails on error
     */
    Future<List<JsonObject>> read(JsonObject query, String collection);
}
