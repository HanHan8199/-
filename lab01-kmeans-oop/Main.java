import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            PointFileReader reader = new PointFileReader();
            List<Point> points = reader.read("input_points.txt");

            KMeans kMeans = new KMeans(2, 100, new EuclideanDistance());
            List<Cluster> result = kMeans.fit(points);

            System.out.println("聚类结果：");

            for (int i = 0; i < result.size(); i++) {
                Cluster cluster = result.get(i);
                System.out.println(
                    "簇 " + (i + 1) + "，质心：" + cluster.getCentroid()
                );

                for (Point point : cluster.getPoints()) {
                    System.out.println("  " + point);
                }
            }

            System.out.println("运行成功");
        } catch (Exception e) {
            System.out.println("程序运行失败：" + e.getMessage());
        }
    }
}
