package com.logandhillon.logangamelib.io;

import lombok.EqualsAndHashCode;

/**
 * A framed packet wraps a byte payload with a packet type and content length frame.
 * <p>
 * Framed packets must be instantiated through packet registries. It is recommended to use one registry for your whole
 * game.
 *
 * @author Logan Dhillon
 * @see PacketRegistry
 */
@EqualsAndHashCode
public final class FramedPacket<T extends Enum<T>> {
    private final T      type;
    private final byte[] payload;

    /**
     * @param type    the {@link T} of packet to send
     * @param payload the raw content of the packet
     */
    FramedPacket(T type, byte[] payload) {
        this.type = type;
        this.payload = payload;
    }

    /**
     * Creates a packet with a null payload.
     *
     * @param type the type of packet to send.
     */
    FramedPacket(T type) {
        this(type, new byte[0]);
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

    @Override
    public String toString() {
        return "FramedPacket[" +
               "type=" + type + ", " +
               "payload=(" + payload.length + " bytes)]";
    }

    public T type() {
        return type;
    }

    public byte[] payload() {
        return payload;
    }
}
