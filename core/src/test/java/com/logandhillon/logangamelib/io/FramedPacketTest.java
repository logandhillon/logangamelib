package com.logandhillon.logangamelib.io;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Logan Dhillon
 */
class FramedPacketTest {
    enum TestPacketType { TEST }

    @Test
    void roundTripSerializationPreservesData() {
        var packet = new FramedPacket<>(TestPacketType.TEST, new byte[]{ 1, 2, 3, 4 });

        assertEquals(packet, FramedPacket.deserialize(packet.serialize(), TestPacketType.class));
    }
}