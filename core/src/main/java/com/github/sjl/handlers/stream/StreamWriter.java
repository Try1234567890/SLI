package com.github.sjl.handlers.stream;

import com.github.sjl.handlers.LoggerWriter;
import com.github.sjl.handlers.LoggerWritingException;
import com.github.sjl.loggers.log.GenericLog;
import com.github.utilities.identifier.Identifier;
import com.github.utilities.options.BooleanOption;
import com.github.utilities.options.IOption;
import com.github.utilities.options.Optionable;
import com.github.utilities.options.Options;
import com.github.utilities.preconditions.Preconditions;

import java.io.OutputStream;
import java.util.Collections;
import java.util.Map;

public class StreamWriter implements LoggerWriter, Optionable<StreamWriter.StreamWriterConfiguration> {
    private final OutputStream stream;
    private StreamWriterConfiguration configuration;

    public StreamWriter(OutputStream stream) {
        this.stream = Preconditions.notNullArgument(stream, "stream");
        this.configuration = new StreamWriterConfiguration();
    }

    public OutputStream getStream() {
        return stream;
    }

    @Override
    public StreamWriterConfiguration getOptions() {
        return configuration;
    }

    @Override
    public Optionable<StreamWriterConfiguration> withOptions(StreamWriterConfiguration streamWriterConfiguration) {
        this.configuration = streamWriterConfiguration;
        return this;
    }

    @Override
    public void wrote(GenericLog log) throws LoggerWritingException {
        try {
            stream.write(log.getMessage().getBytes());
        } catch (Exception e) {
            throw new LoggerWritingException("Failed to write to stream", e);
        }
        if (configuration.isFlushEveryWrite()) flush();
    }

    public void flush() throws LoggerWritingException {
        try {
            stream.flush();
        } catch (Exception e) {
            throw new LoggerWritingException("Failed to flush stream", e);
        }
    }

    public static class StreamWriterConfiguration implements Options {
        private final BooleanOption FLUSH_EVERY_WRITE = new BooleanOption(true);

        public boolean isFlushEveryWrite() {
            return FLUSH_EVERY_WRITE.get();
        }

        public StreamWriterConfiguration withFlushEveryWrite(boolean flushEveryWrite) {
            FLUSH_EVERY_WRITE.set(flushEveryWrite);
            return this;
        }

        public StreamWriterConfiguration flushEveryWrite() {
            FLUSH_EVERY_WRITE.set(true);
            return this;
        }

        public StreamWriterConfiguration notFlushEveryWrite() {
            FLUSH_EVERY_WRITE.set(false);
            return this;
        }

        @Override
        public Map<Identifier, IOption<?>> options() {
            try {
                return Options.retrieve("stream_writer", this, String::toLowerCase);
            } catch (Exception _) {
                return Collections.emptyMap();
            }
        }
    }

}
