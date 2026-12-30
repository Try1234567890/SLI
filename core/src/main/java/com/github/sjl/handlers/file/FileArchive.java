package com.github.sjl.handlers.file;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

final class FileArchive {
    private FileArchive() {}

    static void archive(Path source, Path directory, boolean zip, Instant now) throws IOException {
        Files.createDirectories(directory);
        String name = source.getFileName().toString();
        String prefix = name + "." + now.toString().replace(':', '-');
        if (!zip) {
            move(source, directory, prefix, "");
            return;
        }

        // Publish only a fully closed ZIP. Keep the original until publication succeeds.
        Path temporary = Files.createTempFile(directory, "sjl-", ".tmp");
        try {
            try (ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(temporary))) {
                output.putNextEntry(new ZipEntry(name));
                Files.copy(source, output);
            }
            move(temporary, directory, prefix, ".zip");
        } finally {
            Files.deleteIfExists(temporary);
        }
        Files.delete(source);
    }

    private static void move(Path source, Path directory, String prefix, String extension) throws IOException {
        for (int index = 0; ; index++) {
            String suffix = index == 0 ? "" : "-" + index;
            try {
                Files.move(source, directory.resolve(prefix + suffix + extension));
                return;
            } catch (FileAlreadyExistsException ignored) {
                // Multiple rotations can share a timestamp.
            }
        }
    }
}
