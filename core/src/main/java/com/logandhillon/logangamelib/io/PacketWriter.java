package com.logandhillon.logangamelib.io;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * A packet writer writes length-prefixed byte arrays to an output stream.
 * <p>
 * Packets are serialized by the caller before being passed to {@link PacketWriter#send(byte[])}.
 * <p>
 * This class it {@link AutoCloseable}, and should be used with a try-with-resources statement.
 *
 * @author Logan Dhillon
 */
public class PacketWriter implements AutoCloseable {
    private static final Logger LOG = LoggerContext.getContext().getLogger(PacketWriter.class);

    private final DataOutputStream out;

    /**
     * Creates the internal data stream from an output stream
     *
     * @param out the output stream to write to
     */
    public PacketWriter(OutputStream out) {
        this.out = new DataOutputStream(out);
    }

    /**
     * Writes a serialized packet to the output stream, effectively "sending" it.
     *
     * @param data the serialized packet to send.
     */
    public void send(byte[] data) {
        LOG.debug("Sending packet ({} bytes)", data.length);
        try {
            out.writeInt(data.length);
            out.write(data);
            out.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Closes the internal data stream.
     */
    @Override
    public void close() {
        try {
            out.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
