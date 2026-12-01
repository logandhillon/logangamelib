package com.logandhillon.logangamelib.io;

import lombok.NonNull;

import java.util.Objects;

/**
 * Registers packet codecs to be used in the engine.
 *
 * @param <E> packet type enum
 *
 * @author Logan Dhillon
 */
public final class PacketRegistry<E extends Enum<E>> {
    private static final int MAX_PACKET_TYPES = 256; // 1 byte

    private final E[]              enumById;
    private final PacketCodec<?>[] codecsByOrdinal;

    /**
     * Creates a new packet registry for the given types.
     *
     * @param types enum class defining packet types
     */
    @SuppressWarnings("unchecked")
    public PacketRegistry(@NonNull Class<E> types) {
        E[] constants = types.getEnumConstants();

        if (constants == null || constants.length == 0)
            throw new IllegalArgumentException("Enum has no constants: " + types.getName());

        if (constants.length > MAX_PACKET_TYPES)
            throw new IllegalArgumentException("Enum exceeds " + MAX_PACKET_TYPES + " packet IDs: " + constants.length);

        this.enumById = (E[])new Enum<?>[MAX_PACKET_TYPES];
        System.arraycopy(constants, 0, this.enumById, 0, constants.length);
        this.codecsByOrdinal = new PacketCodec<?>[constants.length];
    }

    /**
     * Sets the codec for an existing packet type.
     *
     * @param type  enum packet type to bind codec to
     * @param codec packet codec
     * @param <T>   payload type
     *
     * @return this registry to allow chained operations
     */
    public <T> PacketRegistry<E> setCodec(@NonNull E type, @NonNull PacketCodec<T> codec) {
        codecsByOrdinal[type.ordinal()] = codec;
        return this;
    }

    /**
     * Encodes a packet type and payload into a framed packet, ready to be sent.
     *
     * @param type    packet type
     * @param payload packet payload
     * @param <T>     payload type
     *
     * @return framed packet
     */
    public <T> FramedPacket<E> encode(E type, T payload) {
        PacketCodec<T> codec = codecFor(type);
        return new FramedPacket<>(type, codec.encode(payload));
    }

    /**
     * Decodes the payload of a framed packet using the registered coded (or {@link PacketCodec#NOP} if not bound)
     *
     * @param packet framed packet to decode
     * @param <T>    type of payload
     *
     * @return payload of framed packet
     */
    public <T> T decode(FramedPacket<E> packet) {
        PacketCodec<T> codec = codecFor(packet.type());
        return codec.decode(packet.payload());
    }

    /**
     * Parses a wire frame into a framed packet.
     *
     * @param frame wire frame/serialized packet
     *
     * @return framed packet containing type and payload
     *
     * @throws IllegalArgumentException if frame is invalid, payload length doesn't match frame, or packet type doesn't
     *                                  exist.
     */
    public FramedPacket<E> parse(byte @NonNull [] frame) {
        if (frame.length < 5) throw new IllegalArgumentException("Frame too short: " + frame.length + " bytes");

        int payloadLength = ((frame[0] & 0xFF) << 24)
                            | ((frame[1] & 0xFF) << 16)
                            | ((frame[2] & 0xFF) << 8)
                            | (frame[3] & 0xFF);

        if (payloadLength < 1 || payloadLength != frame.length - 4)
            throw new IllegalArgumentException("Payload length mismatch: " + payloadLength + " bytes");

        int typeId = frame[4] & 0xFF;
        E type = (typeId < enumById.length) ? enumById[typeId] : null;
        if (type == null) throw new IllegalArgumentException("Unknown packet type: " + typeId);

        int bodyLength = payloadLength - 1;
        byte[] payload = new byte[bodyLength];
        if (bodyLength > 0) System.arraycopy(frame, 5, payload, 0, bodyLength);

        return new FramedPacket<>(type, payload);
    }

    /**
     * Gets the codec for a given packet type
     *
     * @param type enum packet type
     * @param <T>  type of payload
     *
     * @return codec for packet type
     */
    @SuppressWarnings("unchecked")
    private <T> PacketCodec<T> codecFor(@NonNull E type) {
        return (PacketCodec<T>)Objects.requireNonNullElse(codecsByOrdinal[type.ordinal()], PacketCodec.NOP);
    }
}