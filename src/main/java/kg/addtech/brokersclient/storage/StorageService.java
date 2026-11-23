package kg.addtech.brokersclient.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * Сервис для работы с файловым хранилищем.
 * Предоставляет методы для сохранения, загрузки и управления файлами.
 */
public interface StorageService {

    /**
     * Инициализирует хранилище файлов.
     * Создаёт необходимые директории, если они не существуют.
     */
    void init();

    /**
     * Сохраняет загруженный файл в хранилище.
     *
     * @param file        загруженный файл
     * @param newFilename новое имя для сохранения файла
     */
    void store(MultipartFile file, String newFilename);

    /**
     * Загружает список всех файлов из хранилища.
     *
     * @return поток путей ко всем файлам в хранилище
     */
    Stream<Path> loadAll();

    /**
     * Возвращает путь к файлу по его имени.
     *
     * @param filename имя файла
     * @return путь к файлу
     */
    Path load(String filename);

    /**
     * Загружает файл как ресурс для скачивания.
     *
     * @param filename имя файла
     * @return ресурс файла
     */
    Resource loadAsResource(String filename);

}