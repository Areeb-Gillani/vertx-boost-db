package io.github.areebgillani.db.cassandra;

import com.datastax.oss.driver.api.core.cql.Row;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.List;
import java.util.function.Function;

/**
 * Repository interface defining standard CRUD operations for Cassandra.
 * Mirrors the verbs of {@link io.github.areebgillani.db.utils.Repository} and
 * {@link io.github.areebgillani.db.mongo.MongoRepository}, but the shape is CQL:
 * a query string with positional {@code ?} placeholders (not named {@code :param}
 * like the SQL wrapper) and bound values. There is no TupleMapper/RowMapper
 * equivalent — Cassandra's driver has no built-in POJO mapping, so {@code read}
 * takes a plain {@code Function<Row, T>} supplied by the caller.
 * <p>
 * Cassandra writes are upserts by design: {@code INSERT}/{@code UPDATE} with an
 * existing primary key simply overwrites it, there is no separate "does it already
 * exist" branch the way relational databases have. So {@code save}, {@code update},
 * {@code delete}, and {@code saveOrUpdate} are all, honestly, the same operation —
 * "execute this CQL write statement" — kept as separate methods only to match the
 * vocabulary of the other repositories in this library.
 *
 * @param <T> The entity type this repository manages
 */
public interface CassandraRepository<T> {

    /**
     * Executes a CQL write statement (INSERT/UPDATE/DELETE all behave as upserts
     * in Cassandra, so this single operation backs save/update/delete/saveOrUpdate).
     * @param query CQL statement with positional '?' placeholders
     * @param params Values bound to the placeholders, in order
     * @return Future containing true if successful, fails on error
     */
    Future<Boolean> save(String query, Object... params);

    Future<Boolean> update(String query, Object... params);

    Future<Boolean> delete(String query, Object... params);

    Future<Boolean> saveOrUpdate(String query, Object... params);

    /**
     * Reads rows matching the query, mapped to entities via the caller-supplied mapper.
     * @param query CQL SELECT statement with positional '?' placeholders
     * @param mapper Function mapping a driver Row to an entity
     * @param params Values bound to the placeholders, in order
     * @return Future containing list of entities, fails on error
     */
    Future<List<T>> read(String query, Function<Row, T> mapper, Object... params);

    /**
     * Reads raw driver Row objects matching the query.
     * @param query CQL SELECT statement with positional '?' placeholders
     * @param params Values bound to the placeholders, in order
     * @return Future containing list of Row objects, fails on error
     */
    Future<List<Row>> readRows(String query, Object... params);

    /**
     * Reads rows matching the query, converted to JsonObjects column-by-column.
     * @param query CQL SELECT statement with positional '?' placeholders
     * @param params Values bound to the placeholders, in order
     * @return Future containing list of JsonObjects, fails on error
     */
    Future<List<JsonObject>> read(String query, Object... params);
}
