import java.io.IOException;
import java.io.Serializable;
import java.util.List;

public interface Repository<T extends Serializable> {
    void add(T entity);
    List<T> getAll();
    void save(String filePath) throws IOException;
    void load(String filePath) throws IOException, ClassNotFoundException;
}
