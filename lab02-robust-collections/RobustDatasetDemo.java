import java.util.*;

public class RobustDatasetDemo {
    public static void main(String[] args) {
        Set<Point> pointSet = RobustDatasetCleaner.cleanAndLoad("corrupted_points.txt");
        System.out.println("\n=====清洗完成，有效独立点数量：" + pointSet.size() + " =====");
        for (Point p : pointSet) {
            System.out.println(p);
        }

        Map<String, List<Point>> quadrantMap = new HashMap<>();
        quadrantMap.put("Q1", new ArrayList<>());
        quadrantMap.put("Q2", new ArrayList<>());
        quadrantMap.put("Q3", new ArrayList<>());
        quadrantMap.put("Q4", new ArrayList<>());

        for (Point p : pointSet) {
            double x = p.getX();
            double y = p.getY();
            String key;
            if (x > 0 && y > 0) key = "Q1";
            else if (x < 0 && y > 0) key = "Q2";
            else if (x < 0 && y < 0) key = "Q3";
            else key = "Q4";
            quadrantMap.get(key).add(p);
        }

        System.out.println("\n=====按象限分组，每个象限内部按X坐标降序排序=====");
        Comparator<Point> xDescComparator = (a, b) -> Double.compare(b.getX(), a.getX());

        for (Map.Entry<String, List<Point>> entry : quadrantMap.entrySet()) {
            String quad = entry.getKey();
            List<Point> list = entry.getValue();
            Collections.sort(list, xDescComparator);
            System.out.print(quad + "：");
            System.out.println(list);
        }
    }
}