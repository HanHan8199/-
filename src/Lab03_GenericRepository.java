import java.io.*;
import java.util.*;

class Point implements Serializable{
    private static final long serialVersionUID = 1L;
    private int id;
    private double x,y;
    public Point(int id,double x,double y){
        this.id=id;
        this.x=x;
        this.y=y;
    }
    public double getX(){return x;}
    public double getY(){return y;}
    @Override
    public String toString(){
        return String.format("Point{x=%.2f,y=%.2f}",x,y);
    }
}

class StudentRecord implements Serializable{
    private static final long serialVersionUID=1L;
    private String name;
    private int age;
    public StudentRecord(String name,int age){
        this.name=name;
        this.age=age;
    }
    @Override
    public String toString(){
        return "Student{name='"+name+"',age="+age+"}";
    }
}

interface Repository<T extends Serializable>{
    void add(T entity);
    List<T> getAll();
    void save(String filePath) throws IOException;
    void load(String filePath) throws IOException,ClassNotFoundException;
}

class GenericRepository<T extends Serializable> implements Repository<T>{
    private List<T> memoryStore = new ArrayList<>();

    @Override
    public void add(T entity) {
        if(entity!=null) memoryStore.add(entity);
    }

    @Override
    public List<T> getAll() {
        return Collections.unmodifiableList(memoryStore);
    }

    public void addAllFrom(List<? extends T> producerList){
        memoryStore.addAll(producerList);
    }
    public void exportTo(List<? super T> consumerList){
        consumerList.addAll(memoryStore);
    }

    @Override
    public void save(String filePath) throws IOException {
        try(ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(filePath)))){
            oos.writeObject(memoryStore);
            System.out.println("[持久化]写入 "+memoryStore.size()+" 对象 -> "+filePath);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void load(String filePath) throws IOException, ClassNotFoundException {
        try(ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(filePath)))){
            memoryStore = (List<T>) ois.readObject();
            System.out.println("[反序列化]恢复 "+memoryStore.size()+" 对象");
        }
    }
}

public class Lab03_GenericRepository {
    public static void main(String[] args) throws IOException, ClassNotFoundException {

        GenericRepository<Point> pointRepo = new GenericRepository<>();
        pointRepo.add(new Point(1,1.1,2.2));
        pointRepo.add(new Point(2,3.3,4.4));
        pointRepo.save("points.dat");

        GenericRepository<Point> loadPointRepo = new GenericRepository<>();
        loadPointRepo.load("points.dat");
        System.out.println("加载Point数据："+loadPointRepo.getAll());

        GenericRepository<StudentRecord> stuRepo = new GenericRepository<>();
        stuRepo.add(new StudentRecord("ZhangSan",20));
        stuRepo.add(new StudentRecord("LiSi",21));
        stuRepo.save("students.dat");

        GenericRepository<StudentRecord> loadStuRepo = new GenericRepository<>();
        loadStuRepo.load("students.dat");
        System.out.println("加载Student数据："+loadStuRepo.getAll());

        List<Point> src = Arrays.asList(new Point(9,9,9));
        pointRepo.addAllFrom(src);
        List<Object> dest = new ArrayList<>();
        pointRepo.exportTo(dest);
        System.out.println("exportTo结果:"+dest);
    }
}