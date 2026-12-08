package com.iiitb.erp.service;

import com.iiitb.erp.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Saves photographs as files on disk. The database stores only the
 * relative path (e.g. "uploads/6f1c...e2.jpg") in students.photograph_path - never a BLOB.
 */
@Service
public class PhotoStorageService {

    public static final String URL_PREFIX = "uploads/";
    private static final long MAX_BYTES = 2L * 1024 * 1024;
    private static final Logger log = LoggerFactory.getLogger(PhotoStorageService.class);

    private final Path uploadDir;

    public PhotoStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create upload folder " + this.uploadDir, e);
        }
    }

    public Path getUploadDir() {
        return uploadDir;
    }

    /** Validates and saves the image; returns the path to store in the database. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badField("photograph", "Photograph file is empty");
        }
        if (file.getSize() > MAX_BYTES) {
            throw ApiException.badField("photograph", "Photograph must be 2 MB or smaller");
        }
        String ext = switch (String.valueOf(file.getContentType()).toLowerCase()) {
            case "image/jpeg", "image/jpg" -> "jpg";
            case "image/png" -> "png";
            default -> throw ApiException.badField("photograph", "Photograph must be a JPG or PNG image");
        };
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw ApiException.badField("photograph", "Could not read the uploaded photograph");
        }
        if (!isImage(bytes)) {
            throw ApiException.badField("photograph", "The uploaded file is not a valid image");
        }
        String fileName = UUID.randomUUID() + "." + ext;
        try {
            Files.write(uploadDir.resolve(fileName), bytes);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save photograph", e);
        }
        return URL_PREFIX + fileName;
    }

    /** Deletes a stored photograph. Safe to call with null. */
    public void delete(String photographPath) {
        if (photographPath == null || photographPath.isBlank()) {
            return;
        }
        // use only the file name, so a stored path can never point outside the upload folder
        Path file = uploadDir.resolve(Paths.get(photographPath).getFileName().toString()).normalize();
        if (!file.startsWith(uploadDir)) {
            return;
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("Could not delete photograph {}", file, e);
        }
    }

    private static boolean isImage(byte[] bytes) {
        try {
            return ImageIO.read(new ByteArrayInputStream(bytes)) != null;
        } catch (IOException e) {
            return false;
        }
    }
}
