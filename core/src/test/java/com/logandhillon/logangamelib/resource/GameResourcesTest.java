package com.logandhillon.logangamelib.resource;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Logan Dhillon
 */
class GameResourcesTest {
    @Test
    void shouldResolvePackageRelativeResource_whenOwnerConfigured() throws IOException {
        GameResources.configure(GameResourcesTest.class);

        try (var stream = GameResources.getResourceAsStream("game-resource.txt")) {
            assertNotNull(stream);
            assertEquals("package resource", new String(stream.readAllBytes(), StandardCharsets.UTF_8).strip());
        }
    }

    @Test
    void shouldLoadRootResource_whenTextResourceCreated() throws IOException {
        GameResources.configure(GameResourcesTest.class);

        try (var resource = new TextResource("game-root-resource.txt")) {
            assertEquals("root resource", resource.load().strip());
            assertNotNull(resource.url);
        }
    }

    @Test
    void shouldReturnNull_whenResourceDoesNotExist() {
        GameResources.configure(GameResourcesTest.class);

        assertNull(GameResources.getResourceAsStream("/missing-resource.txt"));
    }

    @Test
    void shouldRejectNullOwner_whenConfigured() {
        assertThrows(NullPointerException.class, () -> GameResources.configure(null));
    }
}
