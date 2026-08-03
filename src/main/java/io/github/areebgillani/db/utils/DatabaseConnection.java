package io.github.areebgillani.db.utils;

import io.vertx.core.Future;

/**
 * Minimal lifecycle contract shared by every connection type this library manages
 * (relational or document), so {@code ConnectionManager} can cache and close them
 * uniformly without knowing which database family they belong to.
 */
public interface DatabaseConnection {
    Future<Void> close();
}
