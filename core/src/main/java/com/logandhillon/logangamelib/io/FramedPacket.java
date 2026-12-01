package com.logandhillon.logangamelib.io;

import com.google.protobuf.Message;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * A packet to send between the server or client that contains game-related networking data.
 *
 * @param type    the {@link T} of packet to send
 * @param payload the raw content of the packet
 *
 * @author Logan Dhillon
 */
public record FramedPacket<T extends Enum<T>>(T type, byte[] payload) {
    /**
     * Creates a packet with a null payload.
     *
     * @param type the type of packet to send.
     */
    public FramedPacket(T type) {
        this(type, new byte[0]);
    }

    @Deprecated
    public FramedPacket(T type, String payload) {
        this(type, payload.getBytes(StandardCharsets.UTF_8));
    }

    public FramedPacket(T type, Message proto) {
        this(type, proto.toByteArray());
    }

    /**
     * Turns this packet into a length-prefixed byte array that can be sent.
     * <p>
     * Format: [4-byte payload length][1-byte type][payload bytes]
     *
     * @return the serialized byte array.
     */
    public byte[] serialize() {
        int totalLength = 4 + 1 + payload.length; // 4 bytes for length, 1 for type
        byte[] out = new byte[totalLength];

        // write length of the payload (1 byte type + payload)
        int payloadLength = 1 + payload.length;
        out[0] = (byte)((payloadLength >> 24) & 0xFF);
        out[1] = (byte)((payloadLength >> 16) & 0xFF);
        out[2] = (byte)((payloadLength >> 8) & 0xFF);
        out[3] = (byte)(payloadLength & 0xFF);

        // write type
        // TODO: this only works for enums with ≤256 constants, change packet type system
        out[4] = (byte)type.ordinal();

        // write payload
        System.arraycopy(payload, 0, out, 5, payload.length);

        return out;
    }

    /**
     * Deserializes a length-prefixed byte array to a {@link FramedPacket}.
     *
     * @param data the raw packet content as a byte array
     *
     * @return the deserialized game packet
     */
    public static <E extends Enum<E>> FramedPacket<E> deserialize(byte[] data, Class<E> enumClass) {
        // packet is missing data
        if (data.length < 5) return null;

        // read payload length
        int payloadLength = ((data[0] & 0xFF) << 24) |
                            ((data[1] & 0xFF) << 16) |
                            ((data[2] & 0xFF) << 8) |
                            (data[3] & 0xFF);

        // payload length does not match expected length
        if (payloadLength != data.length - 4) return null;

        E[] constants = enumClass.getEnumConstants();
        int typeIndex = data[4];

        // packet type out of range
        if (typeIndex < 0 || typeIndex >= constants.length) return null;

        byte[] payload = new byte[payloadLength - 1];
        System.arraycopy(data, 5, payload, 0, payload.length);
        return new FramedPacket<>(constants[typeIndex], payload);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FramedPacket<?> that = (FramedPacket<?>)o;
        return Objects.equals(type, that.type) && Objects.deepEquals(payload, that.payload);
    }
}
