
package de.setre.videostream.controller;

import de.setre.videostream.service.MediaService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/media")
public class CoverController {

    private final MediaService mediaService;

    public CoverController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping("/cover")
    public ResponseEntity<Resource> getCover(
            @RequestParam(required = false, defaultValue = "")
            String path) {

        try {

            Path coverPath = mediaService.getCoverPath(path);

            if (coverPath == null) {
                return ResponseEntity.notFound().build();
            }

            String filename = coverPath.getFileName()
                    .toString()
                    .toLowerCase();

            MediaType mediaType = switch (filename.substring(
                    filename.lastIndexOf('.') + 1
            )) {
                case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;
                case "png" -> MediaType.IMAGE_PNG;
                case "webp" -> MediaType.parseMediaType("image/webp");
                default -> MediaType.APPLICATION_OCTET_STREAM;
            };

            Resource resource = new FileSystemResource(coverPath);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .cacheControl(CacheControl.noCache())
                    .body(resource);

        } catch (java.nio.file.NoSuchFileException e) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Verzeichnis existiert nicht"
            );

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()
            );

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Cover konnte nicht geladen werden"
            );
        }

    }
}
