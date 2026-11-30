package com.logandhillon.logangamelib.scene;

import com.logandhillon.logangamelib.api.input.InputHandler;
import com.logandhillon.logangamelib.entity.Entity;
import com.logandhillon.logangamelib.entity.physics.CollisionEntity;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

/**
 * @author Logan Dhillon
 */
class GameSceneTest {
    private static class TestScene extends GameScene<Object> {}

    @Nested
    class Lifecycle {
        @Test
        void shouldFail_whenSceneStartedTwice() {
            var scene = new TestScene();
            var input = mock(InputHandler.class);
            scene.start(input);

            assertThrows(IllegalStateException.class, () -> scene.start(input), "game scene cannot be started twice");
        }

        @Test
        void shouldCloseSceneComponents_whenSceneStopped() {
            var scene = new TestScene();
            var input = mock(InputHandler.class);
            scene.stop();

            assertThrows(IllegalStateException.class, () -> scene.start(input), "scene cannot start after stopping");
            assertThrows(
                    IllegalStateException.class, () -> scene.addEntity(mock(Entity.class)),
                    "cannot add entity to closed scene");
            assertThrows(IllegalStateException.class, scene::input, "scene input handler doesn't exist after closing");
        }
    }

    @Nested
    class Collisions {
        /**
         * Creates a 10 sq unit collision entity
         */
        private CollisionEntity box(float x, float y) {
            return mock(
                    CollisionEntity.class, withSettings()
                            .useConstructor(x, y, 10f, 10f)
                            .defaultAnswer(CALLS_REAL_METHODS));
        }

        @ParameterizedTest(name = "{3}: box at (0,0) and box at ({0},{1}) -> collides={2}")
        @CsvSource({
                "5,  5,  true,  overlapping",
                "10, 0,  false, touching right edge",
                "0,  10, false, touching bottom edge",
                "10, 10, false, touching corner",
                "20, 20, false, separate"
        })
        void shouldReturnTrue_WhenEntitiesCollide(float x2, float y2, boolean expected) {
            assertEquals(expected, new TestScene().checkCollision(box(0, 0), box(x2, y2)));
        }

        @Test
        void shouldGetCollider_whenEntitiesCollide() {
            var scene = new TestScene();
            var boxes = new CollisionEntity[]{ box(0, 0), box(5, 5), box(100, 100) };
            for (var box: boxes) scene.addEntity(box);

            assertAll(
                    () -> assertEquals(
                            boxes[1], scene.getEntityCollision(boxes[0], e -> true), "box 0 collides with box 1"),
                    () -> assertEquals(
                            boxes[0], scene.getEntityCollision(boxes[1], e -> true), "box 1 collides with box 0"),
                    () -> assertNull(scene.getEntityCollision(boxes[2], e -> true), "box 2 has no collisions"),
                    () -> assertEquals(
                            boxes[2], scene.getCollisionAt(100f, 100f, 1f, 1f, null), "box 2 collides at (100,100)")
            );
        }
    }
}