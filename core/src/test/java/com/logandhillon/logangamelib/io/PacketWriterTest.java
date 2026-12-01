package com.logandhillon.logangamelib.io;

import com.logandhillon.logangamelib.io.PacketRegistryTest.TestPacketType;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Logan Dhillon
 */
class PacketWriterTest {
    @Test
    void sentPacketEqualsOriginal() {
        var stream = new ByteArrayOutputStream();
        var packet = new FramedPacket<>(TestPacketType.HELLO, new byte[]{ 0, 1, 2, 3 });

        try (var writer = new PacketWriter(stream)) {
            writer.send(packet);
        }

        assertTrue(Objects.deepEquals(packet.serialize(), stream.toByteArray()));
    }
}