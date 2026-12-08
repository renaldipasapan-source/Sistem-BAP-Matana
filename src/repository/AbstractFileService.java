package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractFileService<T> implements FileService<T> {
    protected final Path filePath;

    public AbstractFileService(String filePath) {
        this.filePath = Path.of(filePath);
    }

    protected void ensureParentDirExists() throws IOException {
        if (filePath.getParent() != null && Files.notExists(filePath.getParent())) {
            Files.createDirectories(filePath.getParent());
        }
    }

    @Override
    public List<T> load() throws IOException {
        List<T> hasil = new ArrayList<>();
        if (Files.notExists(filePath)) {
            return hasil;
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (!line.isBlank()) {
                T item = parse(line);
                if (item != null) {
                    hasil.add(item);
                }
            }
        }
        return hasil;
    }

    @Override
    public void save(List<T> data) throws IOException {
        ensureParentDirExists();
        List<String> lines = new ArrayList<>();
        for (T item : data) {
            lines.add(toLine(item));
        }
        Files.write(filePath, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    protected abstract T parse(String line);
    protected abstract String toLine(T item);
}