package com.logandhillon.logangamelib.io;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Logan Dhillon
 */
class GamePacketTest {
    enum TestPacketType { TEST }

    @Test
    void roundTripSerializationPreservesData() {
        var packet = new GamePacket<>(TestPacketType.TEST, new byte[]{ 1, 2, 3, 4 });

        assertEquals(packet, GamePacket.deserialize(packet.serialize(), TestPacketType.class));
    }
}