package com.logandhillon.logangamelib.io;

/**
 * Represents the encoding and decoding process for an IO packet.
 *
 * @author Logan Dhillon
 */
public interface PacketCodec<T> {
    /**
     * Encodes the given packet to serialized bytes.
     */
    byte[] encode(T packet);

    /**
     * Decodes serial bytes to an ordered packet.
     */
    T decode(byte[] payload);
}
