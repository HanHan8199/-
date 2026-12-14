import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GenericRepository<T extends Serializable> implements Repository<T> {
    private List<T> memoryStore = new ArrayList<>();

    @Override
    public void add(T entity) {
        if (entity != null) {
            memoryStore.add(entity);
        }
    }

    @Override
    public List<T> getAll() {
        return Collections.unmodifiableList(memoryStore);
    }

    // PECS 生产者 ? extends T
    public void addAllFrom(List<? extends T> producerList) {
        for (T item : producerList) {
            memoryStore.add(item);
        }
    }

    // PECS 消费者 ? super T
    public void exportTo(List<? super T> consumerList) {
        consumerList.addAll(memoryStore);
    }

    @Override
    public void save(String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filePath)))) {
            oos.writeObject(memoryStore);
            System.out.println("[持久化] 成功写入 " + memoryStore.size() + " 个对象至: " + filePath);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void load(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(filePath)))) {
            this.memoryStore = (List<T>) ois.readObject();
            System.out.println("[恢复] 成功从文件反序列化还原 " + memoryStore.size() + " 个对象");
        }
    }
}
