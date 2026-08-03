package io.github.areebgillani.db.boost;

import io.github.areebgillani.db.cassandra.CassandraConnection;
import io.github.areebgillani.db.db2.DB2Connection;
import io.github.areebgillani.db.mongo.MongoConnection;
import io.github.areebgillani.db.mssql.MSSQLConnection;
import io.github.areebgillani.db.mysql.MySQLConnection;
import io.github.areebgillani.db.oracle.OracleConnection;
import io.github.areebgillani.db.postgres.PostgresConnection;
import io.github.areebgillani.db.utils.DatabaseConnection;
import io.vertx.core.Future;
import io.vertx.core.internal.logging.Logger;
import io.vertx.core.internal.logging.LoggerFactory;
import io.vertx.core.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages database connections with support for multiple named connections.
 * Connections are cached and reused for the same connection name.
 * Thread-safe implementation using ConcurrentHashMap.
 */
public class ConnectionManager {
    private static final Logger logger = LoggerFactory.getLogger(ConnectionManager.class);
    private static final ConcurrentHashMap<String, DatabaseConnection> dbConnectionMap = new ConcurrentHashMap<>();

    private ConnectionManager() {
        // Private constructor to prevent instantiation
    }

    /**
     * Creates a new database connection based on the configuration.
     */
    private static DatabaseConnection createDatabaseConnection(String connectionName, JsonObject config) {
        JsonObject dbConnections = config.getJsonObject("dbConnections");
        if (dbConnections == null) {
            throw new IllegalArgumentException("Missing 'dbConnections' in configuration");
        }

        JsonObject conf = dbConnections.getJsonObject(connectionName);
        if (conf == null) {
            throw new IllegalArgumentException("No database configuration found for connection: " + connectionName);
        }

        String dbTypeStr = conf.getString("dbType");
        if (dbTypeStr == null) {
            throw new IllegalArgumentException("Missing 'dbType' in configuration for connection: " + connectionName);
        }

        DatabaseType dbType;
        try {
            dbType = DatabaseType.valueOf(dbTypeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid database type: " + dbTypeStr + ". Supported types: MYSQL, POSTGRESQL, ORACLE, MSSQL, DB2, MONGODB, CASSANDRA");
        }

        logger.info("Creating database connection: " + connectionName + " (type: " + dbType + ")");

        return switch (dbType) {
            case POSTGRESQL -> PostgresConnection.getInstance(conf);
            case MYSQL -> MySQLConnection.getInstance(conf);
            case ORACLE -> OracleConnection.getInstance(conf);
            case MSSQL -> MSSQLConnection.getInstance(conf);
            case DB2 -> DB2Connection.getInstance(conf);
            case MONGODB -> MongoConnection.getInstance(conf);
            case CASSANDRA -> CassandraConnection.getInstance(conf);
        };
    }

    /**
     * Gets or creates a database connection for the given connection name.
     * Connections are cached and reused.
     *
     * @param connectionName The name of the connection as defined in config
     * @param config The application configuration containing dbConnections
     * @return The database connection
     */
    @SuppressWarnings("unchecked")
    public static <T extends DatabaseConnection> T getDBConnection(String connectionName, JsonObject config) {
        return (T) dbConnectionMap.computeIfAbsent(connectionName, key -> createDatabaseConnection(key, config));
    }

    /**
     * Checks if a connection with the given name exists.
     */
    public static boolean hasConnection(String connectionName) {
        return dbConnectionMap.containsKey(connectionName);
    }

    /**
     * Removes and closes a specific connection.
     *
     * @param connectionName The name of the connection to remove
     * @return Future that completes when the connection is closed
     */
    public static Future<Void> removeConnection(String connectionName) {
        DatabaseConnection connection = dbConnectionMap.remove(connectionName);
        if (connection != null) {
            logger.info("Closing database connection: " + connectionName);
            return connection.close();
        }
        return Future.succeededFuture();
    }

    /**
     * Closes all database connections.
     * Should be called during application shutdown.
     *
     * @return Future that completes when all connections are closed
     */
    public static Future<Void> closeAll() {
        logger.info("Closing all database connections (" + dbConnectionMap.size() + " connections)");
        List<Future<Void>> closeFutures = new ArrayList<>();

        for (String connectionName : dbConnectionMap.keySet()) {
            DatabaseConnection connection = dbConnectionMap.remove(connectionName);
            if (connection != null) {
                closeFutures.add(connection.close());
            }
        }

        if (closeFutures.isEmpty()) {
            return Future.succeededFuture();
        }

        return Future.all(closeFutures).mapEmpty();
    }

    /**
     * Gets the number of active connections.
     */
    public static int getConnectionCount() {
        return dbConnectionMap.size();
    }
}
