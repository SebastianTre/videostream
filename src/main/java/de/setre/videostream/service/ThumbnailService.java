
package de.setre.videostream.service;

import de.setre.videostream.config.MediaProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ThumbnailService {

    private final MediaProperties mediaProperties;
    private final MediaService mediaService;

    public ThumbnailService(
            MediaProperties mediaProperties,
            MediaService mediaService) {

        this.mediaProperties = mediaProperties;
        this.mediaService = mediaService;
    }

    public Path getThumbnail(String relativePath)
            throws IOException, InterruptedException {

        // Videopfad validieren
        Path videoPath = mediaService.getVideoPath(relativePath);

        // Thumbnail-Verzeichnis vorbereiten
        Path thumbnailDirectory =
                mediaProperties.getThumbnailDirectory()
                        .toAbsolutePath()
                        .normalize();

        Files.createDirectories(thumbnailDirectory);

        // Dateigröße und Änderungsdatum berücksichtigen
        String cacheKey = createCacheKey(videoPath);

        Path thumbnailPath = thumbnailDirectory.resolve(
                cacheKey + ".jpg"
        );

        // Bereits vorhandenes Thumbnail verwenden
        if (Files.isRegularFile(thumbnailPath)
                && Files.size(thumbnailPath) > 0) {

            return thumbnailPath;
        }

        // Temporäre Ausgabedatei erstellen
        Path temporaryFile = Files.createTempFile(
                thumbnailDirectory,
                "thumbnail-",
                ".jpg"
        );

        try {

            // Zunächst Bild nach 5 Sekunden extrahieren
            boolean success = extractFrame(
                    videoPath,
                    temporaryFile,
                    5
            );

            // Bei kurzen Videos den ersten Frame verwenden
            if (!success) {

                Files.deleteIfExists(temporaryFile);

                Files.createFile(temporaryFile);

                success = extractFrame(
                        videoPath,
                        temporaryFile,
                        0
                );
            }

            if (!success || Files.size(temporaryFile) == 0) {

                throw new IOException(
                        "Thumbnail konnte nicht erstellt werden."
                );
            }

            // Fertiges Thumbnail dauerhaft speichern
            try {

                Files.move(
                        temporaryFile,
                        thumbnailPath,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporaryFile,
                        thumbnailPath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            return thumbnailPath;

        } finally {

            Files.deleteIfExists(temporaryFile);
        }
    }

    private boolean extractFrame(
            Path videoPath,
            Path outputPath,
            int seekSeconds)
            throws IOException, InterruptedException {

        List<String> command = List.of(
                mediaProperties.getFfmpegPath(),

                "-hide_banner",
                "-loglevel", "error",

                "-ss", String.valueOf(seekSeconds),
                "-i", videoPath.toString(),

                "-map", "0:v:0",
                "-frames:v", "1",

                "-vf",
                "scale=640:360:force_original_aspect_ratio=decrease,"
                        + "pad=640:360:(ow-iw)/2:(oh-ih)/2",

                "-an",
                "-sn",
                "-dn",

                "-q:v", "3",
                "-y",

                outputPath.toString()
        );

        ProcessBuilder processBuilder =
                new ProcessBuilder(command);

        processBuilder.redirectError(
                ProcessBuilder.Redirect.DISCARD
        );

        processBuilder.redirectOutput(
                ProcessBuilder.Redirect.DISCARD
        );

        Process process = processBuilder.start();

        boolean finished;

        try {

            finished = process.waitFor(
                    60,
                    TimeUnit.SECONDS
            );

        } catch (InterruptedException e) {

            process.destroyForcibly();
            Thread.currentThread().interrupt();

            throw e;
        }

        if (!finished) {

            process.destroyForcibly();
            process.waitFor();

            return false;
        }

        return process.exitValue() == 0;
    }

    private String createCacheKey(Path videoPath)
            throws IOException {

        long size = Files.size(videoPath);

        long lastModified = Files.getLastModifiedTime(
                videoPath
        ).toMillis();

        String identifier = videoPath.toString()
                + "|" + size
                + "|" + lastModified;

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    identifier.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 wird nicht unterstützt.",
                    e
            );
        }
    }
}
