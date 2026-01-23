package io.github.areebgillani.db.utils;

import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.templates.RowMapper;
import io.vertx.sqlclient.templates.TupleMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository interface defining standard CRUD operations.
 * All methods return Vert.x Futures for consistent async handling.
 *
 * @param <T> The entity type this repository manages
 */
public interface Repository<T> {

    /**
     * Saves a new entity to the database.
     * @param obj The entity to save
     * @param query The SQL insert query with named parameters
     * @param mapper Mapper to convert entity to query parameters
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> save(T obj, String query, TupleMapper<T> mapper);

    /**
     * Updates an existing entity in the database.
     * @param obj The entity to update
     * @param query The SQL update query with named parameters
     * @param mapper Mapper to convert entity to query parameters
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> update(T obj, String query, TupleMapper<T> mapper);

    /**
     * Deletes an entity from the database.
     * @param obj The entity to delete
     * @param query The SQL delete query with named parameters
     * @param mapper Mapper to convert entity to query parameters
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> delete(T obj, String query, TupleMapper<T> mapper);

    /**
     * Reads entities from the database with custom mapping.
     * @param query The SQL select query with named parameters
     * @param mapper Mapper to convert rows to entities
     * @param params Query parameters
     * @return Future containing list of entities, fails on error
     */
    Future<List<T>> read(String query, RowMapper<T> mapper, Map<String, Object> params);

    /**
     * Executes a save or update operation using a map of parameters.
     * @param query The SQL query with named parameters
     * @param hashMap Query parameters
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> saveOrUpdate(String query, HashMap<String, Object> hashMap);

    /**
     * Reads raw Row objects from the database.
     * @param query The SQL select query with named parameters
     * @param params Query parameters
     * @return Future containing list of Row objects, fails on error
     */
    Future<List<Row>> readRows(String query, Map<String, Object> params);

    /**
     * Reads data as JsonObjects from the database.
     * @param query The SQL select query with named parameters
     * @param params Query parameters
     * @return Future containing list of JsonObjects, fails on error
     */
    Future<List<JsonObject>> read(String query, Map<String, Object> params);
}
