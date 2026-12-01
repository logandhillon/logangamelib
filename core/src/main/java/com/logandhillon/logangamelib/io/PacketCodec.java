package com.logandhillon.logangamelib.io;

/**
 * Represents the encoding and decoding process for an IO packet.
 *
 * @param <T> payload type
 *
 * @author Logan Dhillon
 */
public interface PacketCodec<T> {
    /**
     * Represents a no-operation codec, encoding returns no bytes and decoding returns null.
     */
    PacketCodec<?> NOP = new PacketCodec<>() {
        @Override
        public byte[] encode(Object content) {
            return new byte[0];
        }

        @Override
        public Enum<?> decode(byte[] payload) {
            return null;
        }
    };

    /**
     * Encodes the given packet to serialized bytes.
     */
    byte[] encode(T content);

    /**
     * Decodes serial bytes to an ordered packet.
     */
    T decode(byte[] payload);
}
