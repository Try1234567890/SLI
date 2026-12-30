package com.github.sjl.handlers.file;

import com.github.sjl.handlers.LoggerWriter;
import com.github.sjl.handlers.LoggerWritingException;
import com.github.sjl.loggers.log.GenericLog;
import com.github.utilities.identifier.Identifier;
import com.github.utilities.options.IOption;
import com.github.utilities.options.Optionable;
import com.github.utilities.options.Options;
import com.github.utilities.preconditions.Preconditions;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Creates a new UTF-8 log file. Rotation is disabled by default.
 * <pre>{@code
 * FileWriter writer = new FileWriter(Path.of("logs/app.log"));
 * writer.configure(c -> c.rotateWhen(RotationPolicy.maxSize(10 * 1024 * 1024)
 *         .or(RotationPolicy.every(Duration.ofHours(1))))
 *         .archiveTo(Path.of("logs/archive")).withZip(true));
 * }</pre>
 */
public class FileWriter implements LoggerWriter, Optionable<FileWriter.FileWriterConfiguration> {
    private final Path path;
    private final Clock clock;
    private Instant createdAt;
    private volatile FileWriterConfiguration configuration = new FileWriterConfiguration();

    public FileWriter(Path path) {
        this(path, Clock.systemUTC());
    }

    FileWriter(Path path, Clock clock) {
        this.path = Preconditions.notNullArgument(path, "path").toAbsolutePath();
        this.clock = Preconditions.notNullArgument(clock, "clock");
        try {
            if (Files.exists(this.path)) {
                throw new IllegalArgumentException("File already exists: " + path);
            }
            Files.createDirectories(this.path.getParent());
            Files.createFile(this.path);
            createdAt = clock.instant();
        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to create the file at " + path, e);
        }
    }

    public FileWriter(File file) {
        this(file.toPath());
    }

    @Override
    public void wrote(GenericLog log) throws LoggerWritingException {
        append(log.getMessage());
    }

    synchronized void append(String message) {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        if (bytes.length == 0) return;

        FileWriterConfiguration config = configuration;
        try {
            if (config.policy != null && Files.exists(path)) {
                long size = Files.size(path);
                Instant now = clock.instant();
                if (size > 0 && config.policy.shouldRotate(size, bytes.length, Duration.between(createdAt, now))) {
                    Path directory = config.directory == null ? path.getParent() : config.directory;
                    FileArchive.archive(path, directory, config.zip, now);
                    createdAt = now;
                }
            }
            Files.write(path, bytes, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new LoggerWritingException("Failed to rotate or write to file: " + path, e);
        }
    }

    @Override
    public FileWriterConfiguration getOptions() {
        return configuration;
    }

    @Override
    public Optionable<FileWriterConfiguration> withOptions(FileWriterConfiguration fileWriterConfiguration) {
        this.configuration = fileWriterConfiguration;
        return this;
    }

    public static class FileWriterConfiguration implements Options {
        private RotationPolicy policy;
        private Path directory;
        private boolean zip;

        public FileWriterConfiguration rotateWhen(RotationPolicy policy) {
            this.policy = Objects.requireNonNull(policy, "policy");
            return this;
        }

        /**
         * Defaults to the active file's directory.
         */
        public FileWriterConfiguration archiveTo(Path directory) {
            this.directory = Objects.requireNonNull(directory, "directory");
            return this;
        }

        /**
         * By default, rotated files are moved without compression.
         */
        public FileWriterConfiguration withZip(boolean zip) {
            this.zip = zip;
            return this;
        }

        @Override
        public Map<Identifier, IOption<?>> options() {
            try {
                return Options.retrieve("file_writer", this, String::toLowerCase);
            } catch (Exception _) {
                return Collections.emptyMap();
            }
        }
    }
}
