package kg.addtech.brokersclient.storage.impl;

import kg.addtech.brokersclient.configuration.property.StorageProperties;
import kg.addtech.brokersclient.exception.StorageException;
import kg.addtech.brokersclient.storage.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Реализация сервиса хранилища на основе файловой системы.
 * Сохраняет файлы в локальную директорию, указанную в конфигурации.
 */
@Service
public class FileSystemStorageService implements StorageService {

    private final Path rootLocation;

    /**
     * Создаёт экземпляр сервиса с указанными настройками хранилища.
     *
     * @param storageProperties настройки хранилища, содержащие путь к директории
     */
    @Autowired
    public FileSystemStorageService(StorageProperties storageProperties) {
        rootLocation = Paths.get(storageProperties.getLocation());
    }

    /**
     * {@inheritDoc}
     *
     * @throws StorageException если файл пустой, содержит недопустимый путь или произошла ошибка записи
     */
    @Override
    public void store(MultipartFile file, String newFilename) {
        String filename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        try {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file " + filename);
            }
            if (filename.contains("..")) {
                // This is a security check
                throw new StorageException("Cannot store file with relative path outside current directory " + filename);
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, this.rootLocation.resolve(newFilename),
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new StorageException("Failed to store file " + filename, e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws StorageException если произошла ошибка при чтении директории
     */
    @Override
    public Stream<Path> loadAll() {
        try {
            return Files.walk(this.rootLocation, 1)
                    .filter(path -> !path.equals(this.rootLocation))
                    .map(this.rootLocation::relativize);
        } catch (IOException e) {
            throw new StorageException("Failed to read stored files", e);
        }

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    /**
     * {@inheritDoc}
     *
     * @throws StorageException если файл не найден или недоступен для чтения
     */
    @Override
    public Resource loadAsResource(String filename) {
        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new StorageException("Could not read file: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new StorageException("Could not read file: " + filename, e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws StorageException если не удалось создать директорию хранилища
     */
    @Override
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }
}
