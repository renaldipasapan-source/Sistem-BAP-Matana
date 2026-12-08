package repository;

import java.io.IOException;
import java.util.List;

public interface FileService<T> {
    List<T> load() throws IOException;
    void save(List<T> data) throws IOException;
}