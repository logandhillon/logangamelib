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
    private static final int MAX_PACKET_TYPES = 256;

    private final E[]              enumById;
    private final PacketCodec<?>[] codecsByOrdinal;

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

    public <T> PacketRegistry<E> register(@NonNull E type, @NonNull PacketCodec<T> codec) {
        codecsByOrdinal[type.ordinal()] = codec;
        return this;
    }

    public <T> FramedPacket<E> toFramedPacket(E type, T message) {
        PacketCodec<T> codec = codecFor(type);
        return new FramedPacket<>(type, codec.encode(message));
    }

    public <T> T decodePayload(E type, byte[] payload) {
        PacketCodec<T> codec = codecFor(type);
        return codec.decode(payload);
    }

    public FramedPacket<E> parseFrame(byte @NonNull [] frame) {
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

    @SuppressWarnings("unchecked")
    private <T> PacketCodec<T> codecFor(@NonNull E type) {
        return (PacketCodec<T>)Objects.requireNonNullElse(codecsByOrdinal[type.ordinal()], PacketCodec.NOP);
    }
}