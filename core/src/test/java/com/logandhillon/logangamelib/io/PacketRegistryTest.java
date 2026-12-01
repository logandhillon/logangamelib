package com.logandhillon.logangamelib.io;

import com.logandhillon.logangamelib.io.FramedPacketTest.TestPacketType;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PacketRegistryTest {
    private static final PacketRegistry<TestPacketType> PACKETS = new PacketRegistry<>(TestPacketType.class)
            .setCodec(
                    TestPacketType.MSG, new PacketCodec<String>() {
                        @Override
                        public byte[] encode(String packet) {
                            return packet.getBytes(StandardCharsets.UTF_8);
                        }

                        @Override
                        public String decode(byte[] payload) {
                            return new String(payload, StandardCharsets.UTF_8);
                        }
                    });

    @Test
    void packetRegistryCodecsPreserveData() {
        String msg = "Hello!";
        var packet = PACKETS.encode(TestPacketType.MSG, msg);

        assertEquals(packet, PACKETS.parse(packet.serialize()));
    }
}