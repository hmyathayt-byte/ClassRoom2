package com.classroom.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Saves uploaded files outside the web application folder and loads them again
 * for download. Files are never executed or served directly by Tomcat.
 */
@Service
public class FileStorageService {

    public static final Set<String> DOCUMENT_EXTENSIONS = Set.of("doc", "docx", "pdf");
    public static final Set<String> ZIP_EXTENSIONS = Set.of("zip");

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;

    private final Path root;

    public FileStorageService() {
        String configured = System.getProperty("classroom.upload.dir");
        String base = configured == null || configured.isBlank()
                ? System.getProperty("catalina.base")
                : configured;
        if (base == null || base.isBlank()) {
            base = System.getProperty("java.io.tmpdir");
        }
        root = Paths.get(base, "classroom-uploads").toAbsolutePath().normalize();
    }

    /**
     * Saves the file and returns the generated name used on disk.
     */
    public String store(MultipartFile file, String folder, Set<String> allowedExtensions) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a file.");
        }

        String originalName = safeName(file.getOriginalFilename());
        String extension = extensionOf(originalName);

        if (allowedExtensions != null && !allowedExtensions.contains(extension)) {
            if (allowedExtensions.equals(ZIP_EXTENSIONS)) {
                throw new IllegalArgumentException("Only ZIP files are allowed.");
            }
            throw new IllegalArgumentException("This file type is not allowed.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("The file is too large. The maximum size is 10 MB.");
        }

        Path folderPath = folderPath(folder);
        String storedName = UUID.randomUUID().toString().replace("-", "")
                + (extension.isEmpty() ? "" : "." + extension);
        Path target = folderPath.resolve(storedName).normalize();
        if (!target.startsWith(folderPath)) {
            throw new IllegalArgumentException("Invalid file name.");
        }
        file.transferTo(target.toFile());
        return storedName;
    }

    /**
     * Saves a student submission without restricting the file type.
     */
    public String storeAny(MultipartFile file, String folder) throws IOException {
        return store(file, folder, null);
    }

    public Resource load(String folder, String storedFileName) {
        if (storedFileName == null || storedFileName.contains("/")
                || storedFileName.contains("\\") || storedFileName.contains("..")) {
            throw new IllegalArgumentException("Invalid file name.");
        }
        Path path = root.resolve(folder).resolve(storedFileName).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("The file could not be found.");
        }
        return new FileSystemResource(path);
    }

    public String displayName(MultipartFile file) {
        return safeName(file == null ? null : file.getOriginalFilename());
    }

    public String safeName(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            return "file";
        }

        String name = originalName.trim();
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (name.isBlank()) {
            name = "file";
        }
        if (name.length() > 120) {
            String extension = extensionOf(name);
            if (extension.isEmpty() || extension.length() > 10) {
                name = name.substring(0, 120);
            } else {
                name = name.substring(0, 120 - extension.length() - 1) + "." + extension;
            }
        }
        return name;
    }

    private String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase();
    }

    private Path folderPath(String folder) throws IOException {
        if (folder == null || !folder.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid upload folder.");
        }
        Path path = root.resolve(folder).normalize();
        if (!path.startsWith(root)) {
            throw new IllegalArgumentException("Invalid upload folder.");
        }
        Files.createDirectories(path);
        return path;
    }
}
