package com.logandhillon.logangamelib.resource;

import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

/**
 * Resolves game resources relative to the class that owns them.
 * <p>
 * Configure this once during game startup, before loading assets, using {@link #configure(Class)} and wiring in the
 * resource-owning class.
 * <p>
 * Note: The JavaFX game launcher configures it automatically.
 *
 * @author Logan Dhillon
 */
public final class GameResources {
    private static volatile Class<?> owner;

    private GameResources() {}

    /**
     * Sets the class used to resolve all game resources.
     *
     * @param resourceOwner game class whose module or class loader contains the resources
     */
    public static void configure(Class<?> resourceOwner) {
        owner = Objects.requireNonNull(resourceOwner, "resourceOwner");
    }

    /**
     * Finds a resource using standard {@link Class#getResourceAsStream(String)} path semantics.
     *
     * @param path resource path; a leading slash resolves from the resource root
     *
     * @return the resource stream, or {@code null} if it does not exist
     *
     * @throws IllegalStateException if no resource owner has been configured
     */
    public static InputStream getResourceAsStream(String path) {
        return getOwner().getResourceAsStream(path);
    }

    /**
     * Finds a resource using standard {@link Class#getResource(String)} path semantics.
     *
     * @param path resource path; a leading slash resolves from the resource root
     *
     * @return the resource URL, or {@code null} if it does not exist
     *
     * @throws IllegalStateException if no resource owner has been configured
     */
    public static URL getResource(String path) {
        return getOwner().getResource(path);
    }

    private static Class<?> getOwner() {
        Class<?> current = owner;
        if (current == null) throw new IllegalStateException("GameResources has not been configured");
        return current;
    }
}
