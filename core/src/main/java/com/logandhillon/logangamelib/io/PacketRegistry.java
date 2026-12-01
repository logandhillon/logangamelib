package com.logandhillon.logangamelib.io;

/**
 * Registers packet codecs to be used in the engine.
 *
 * @param <E> packet type enum
 *
 * @author Logan Dhillon
 */
public final class PacketRegistry<E extends Enum<E>> {
    private final PacketCodec<?>[] codecsById = new PacketCodec<?>[256];
    private final E[]              enumById;

    @SuppressWarnings("unchecked")
    public PacketRegistry(Class<E> enumClass) {
        E[] constants = enumClass.getEnumConstants();
        if (constants.length > 256) {
            throw new IllegalArgumentException("Enum exceeds 256 single-byte packet IDs");
        }
        this.enumById = (E[])new Enum<?>[256];
        System.arraycopy(constants, 0, this.enumById, 0, constants.length);
    }

    public <T> void register(E type, PacketCodec<T> codec) {
        codecsById[type.ordinal()] = codec;
    }

    public E typeFromId(int id) {
        return (id >= 0 && id < enumById.length) ? enumById[id] : null;
    }

    @SuppressWarnings("unchecked")
    public <T> PacketCodec<T> codecFor(E type) {
        return (PacketCodec<T>)codecsById[type.ordinal()];
    }
}