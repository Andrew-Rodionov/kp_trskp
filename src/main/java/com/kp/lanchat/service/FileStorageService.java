package com.kp.lanchat.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;


/**
 * Сервис для сохранения загружаемых файлов на локальную файловую систему.
 * Создаёт директории `uploads/avatars` и `uploads/files` и предоставляет
 * методы для сохранения аватаров и общих файлов.
 */
@Service
public class FileStorageService {

    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final Path uploadRoot;

    /**
     * Конструктор сервиса хранения файлов. Создаёт папки `avatars` и `files`.
     * @param uploadDir базовая директория для загрузок (по умолчанию `uploads`)
     */
    public FileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) throws IOException {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadRoot.resolve("avatars"));
        Files.createDirectories(uploadRoot.resolve("files"));
    }
    /**
     * Сохранить аватар пользователя в `uploads/avatars`.
     * Валидирует тип файла и формирует уникальное имя.
     * @return публичный относительный URL к сохранённому аватару
     */
    public String storeAvatar(MultipartFile file, Long userId) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED.contains(contentType)) {
            throw new IllegalArgumentException("Only JPEG, PNG, WEBP, GIF are allowed");
        }
        String ext = switch (contentType) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            default -> "jpg";
        };
        String filename = "user-" + userId + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        Path target = uploadRoot.resolve("avatars").resolve(filename);
        Files.copy(file.getInputStream(), target);
        return "/uploads/avatars/" + filename;
    }

    /**
     * Сохранить общий файл в `uploads/files`.
     * Сохраняет оригинальное расширение и возвращает относительный URL.
     */
    public String storeFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        String originalName = file.getOriginalFilename();
        String safeName = originalName == null ? "file" : Paths.get(originalName).getFileName().toString();
        String extension = "";
        int dotIndex = safeName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = safeName.substring(dotIndex);
        }
        String filename = "file-" + UUID.randomUUID().toString().substring(0, 8) + extension;
        Path target = uploadRoot.resolve("files").resolve(filename);
        Files.copy(file.getInputStream(), target);
        return "/uploads/files/" + filename;
    }
}
