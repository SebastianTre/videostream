
package de.setre.videostream.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "app.media")
public class MediaProperties {

    private Path rootPath;

    private String ffprobePath;

    private String ffmpegPath;

    private Path thumbnailDirectory;

    public Path getRootPath() {
        return rootPath;
    }

    public void setRootPath(Path rootPath) {
        this.rootPath = rootPath;
    }

    public String getFfprobePath() {
        return ffprobePath;
    }

    public void setFfprobePath(String ffprobePath) {
        this.ffprobePath = ffprobePath;
    }

    public String getFfmpegPath() {
        return ffmpegPath;
    }

    public void setFfmpegPath(String ffmpegPath) {
        this.ffmpegPath = ffmpegPath;
    }

    public Path getThumbnailDirectory() {
        return thumbnailDirectory;
    }

    public void setThumbnailDirectory(Path thumbnailDirectory) {
        this.thumbnailDirectory = thumbnailDirectory;
    }
}
