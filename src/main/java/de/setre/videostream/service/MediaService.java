
package de.setre.videostream.service;

import de.setre.videostream.config.MediaProperties;
import de.setre.videostream.dto.MediaItemDto;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Stream;
import java.nio.file.LinkOption;

@Service
public class MediaService {

    private final MediaProperties mediaProperties;

    private static final Set<String> VIDEO_EXTENSIONS = Set.of(
            "mkv",
            "mp4",
            "avi",
            "mov",
            "wmv",
            "m4v",
            "mpg",
            "mpeg",
            "ts",
            "webm"
    );

    public MediaService(MediaProperties mediaProperties) {
        this.mediaProperties = mediaProperties;
    }

    public List<MediaItemDto> getMediaItems(String relativePath)
            throws IOException {

        Path rootPath = mediaProperties.getRootPath()
                .toAbsolutePath()
                .normalize();

        Path currentPath = rootPath.resolve(
                relativePath == null ? "" : relativePath
        ).normalize();

        // Sicherheitsprüfung: Zugriff nur innerhalb des Medienordners
        if (!currentPath.startsWith(rootPath)) {
            throw new IllegalArgumentException(
                    "Ungültiger Medienpfad"
            );
        }

        if (!Files.isDirectory(currentPath)) {
            throw new IllegalArgumentException(
                    "Verzeichnis existiert nicht"
            );
        }

        try (Stream<Path> paths = Files.list(currentPath)) {

            return paths
                    .filter(path -> Files.isDirectory(path)
                            || isVideoFile(path))
                    .map(path -> {

                        boolean isDirectory =
                                Files.isDirectory(path);

                        long size = 0;

                        if (!isDirectory) {
                            try {
                                size = Files.size(path);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }

                        String itemPath = rootPath
                                .relativize(path)
                                .toString()
                                .replace("\\", "/");

                        String coverUrl = isDirectory
                                ? findCover(path, rootPath)
                                : null;

                        return new MediaItemDto(
                                path.getFileName().toString(),
                                itemPath,
                                isDirectory,
                                size,
                                coverUrl
                        );
                    })
                    .sorted((a, b) -> {

                        // Ordner zuerst
                        if (a.directory() != b.directory()) {
                            return a.directory() ? -1 : 1;
                        }

                        return a.name().compareToIgnoreCase(b.name());
                    })
                    .toList();
        }
    }

    private boolean isVideoFile(Path path) {

        String filename = path.getFileName()
                .toString();

        int dotIndex = filename.lastIndexOf('.');

        if (dotIndex < 0) {
            return false;
        }

        String extension = filename
                .substring(dotIndex + 1)
                .toLowerCase();

        return VIDEO_EXTENSIONS.contains(extension);
    }

    public Path getVideoPath(String relativePath) {

        Path rootPath = mediaProperties.getRootPath()
                .toAbsolutePath()
                .normalize();

        Path videoPath = rootPath.resolve(relativePath)
                .normalize();

        // Zugriff außerhalb des Medienordners verhindern
        if (!videoPath.startsWith(rootPath)) {
            throw new IllegalArgumentException(
                    "Ungültiger Medienpfad"
            );
        }

        // Symbolische Links nicht außerhalb des Medienordners zulassen
        try {
            Path realRoot = rootPath.toRealPath();
            Path realVideo = videoPath.toRealPath();

            if (!realVideo.startsWith(realRoot)) {
                throw new IllegalArgumentException(
                        "Zugriff außerhalb des Medienordners nicht erlaubt"
                );
            }

            if (!Files.isRegularFile(realVideo, LinkOption.NOFOLLOW_LINKS)) {
                throw new IllegalArgumentException(
                        "Datei ist keine gültige Videodatei"
                );
            }

            if (!isVideoFile(realVideo)) {
                throw new IllegalArgumentException(
                        "Dateiformat wird nicht unterstützt"
                );
            }

            return realVideo;

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Videodatei konnte nicht gefunden werden"
            );
        }
    }



    private static final List<String> COVER_FILENAMES = List.of(
            "cover.jpg",
            "cover.png",
            "cover.webp",
            "poster.jpg",
            "poster.png",
            "folder.jpg",
            "folder.png"
    );


    private String findCover(Path directory, Path rootPath) {

        for (String filename : COVER_FILENAMES) {

            Path coverPath = directory.resolve(filename);

            if (Files.isRegularFile(coverPath, LinkOption.NOFOLLOW_LINKS)) {

                try {
                    Path realRoot = rootPath.toRealPath();
                    Path realCover = coverPath.toRealPath();

                    if (!realCover.startsWith(realRoot)) {
                        continue;
                    }

                    String relativePath = rootPath
                            .relativize(directory)
                            .toString()
                            .replace("\\", "/");

                    return "/api/media/cover?path=" +
                            java.net.URLEncoder.encode(
                                    relativePath,
                                    java.nio.charset.StandardCharsets.UTF_8
                            );

                } catch (IOException e) {
                    // Nächstes Cover prüfen
                }
            }
        }

        return null;
    }


    public Path getCoverPath(String relativePath) throws IOException {

        Path rootPath = mediaProperties.getRootPath()
                .toAbsolutePath()
                .normalize();

        Path directory = rootPath.resolve(
                relativePath == null ? "" : relativePath
        ).normalize();

        // Zugriff außerhalb des Medienordners verhindern
        if (!directory.startsWith(rootPath)) {
            throw new IllegalArgumentException(
                    "Ungültiger Medienpfad"
            );
        }

        // Prüfen, ob das Verzeichnis existiert
        if (!Files.exists(directory)) {
            throw new java.nio.file.NoSuchFileException(
                    directory.toString()
            );
        }

        // Tatsächliche Verzeichnispfade überprüfen
        Path realRoot = rootPath.toRealPath();
        Path realDirectory = directory.toRealPath();

        if (!realDirectory.startsWith(realRoot)) {
            throw new IllegalArgumentException(
                    "Zugriff außerhalb des Medienordners nicht erlaubt"
            );
        }

        if (!Files.isDirectory(realDirectory)) {
            throw new IllegalArgumentException(
                    "Verzeichnis existiert nicht"
            );
        }

        // Passendes Cover suchen
        for (String filename : COVER_FILENAMES) {

            Path coverPath = realDirectory.resolve(filename);

            if (Files.isRegularFile(
                    coverPath,
                    LinkOption.NOFOLLOW_LINKS
            )) {

                Path realCover = coverPath.toRealPath();

                if (!realCover.startsWith(realRoot)) {
                    continue;
                }

                return realCover;
            }
        }

        return null;
    }



}
