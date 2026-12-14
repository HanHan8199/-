import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RepositoryDemo {
    public static void main(String[] args) {
        try {
            // =========测试 Point 仓储=========
            GenericRepository<Point> pointRepo = new GenericRepository<>();
            pointRepo.add(new Point(1, 1.0, 2.0));
            pointRepo.add(new Point(2, 3.0, 4.0));
            pointRepo.add(new Point(3, 5.0, 6.0));

            String pointFile = "points.dat";
            pointRepo.save(pointFile);

            GenericRepository<Point> loadPointRepo = new GenericRepository<>();
            loadPointRepo.load(pointFile);
            System.out.println("加载回来的Point集合：" + loadPointRepo.getAll());

            // PECS 测试
            List<Point> tempList = new ArrayList<>(loadPointRepo.getAll());
            GenericRepository<Point> repo2 = new GenericRepository<>();
            repo2.addAllFrom(tempList);
            List<Object> exportList = new ArrayList<>();
            repo2.exportTo(exportList);
            System.out.println("exportTo导出：" + exportList);

            // =========测试 StudentRecord仓储=========
            GenericRepository<StudentRecord> stuRepo = new GenericRepository<>();
            stuRepo.add(new StudentRecord("1250101", "ZhangSan", 88.5));
            stuRepo.add(new StudentRecord("1250102", "LiSi", 92.0));

            String stuFile = "students.dat";
            stuRepo.save(stuFile);

            GenericRepository<StudentRecord> loadStuRepo = new GenericRepository<>();
            loadStuRepo.load(stuFile);
            System.out.println("加载回来的Student集合：" + loadStuRepo.getAll());

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}