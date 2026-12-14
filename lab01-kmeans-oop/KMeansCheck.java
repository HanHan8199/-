import java.util.List;

public class KMeansCheck {
    public static void main(String[] args) {
        List<Point> data = List.of(
            new Point(1, 1),
            new Point(2, 2),
            new Point(10, 10),
            new Point(11, 11)
        );

        KMeans kMeans = new KMeans(2, 100, new EuclideanDistance());
        List<Cluster> result = kMeans.fit(data);

        if (result.size() != 2) {
            throw new AssertionError("簇数量不正确");
        }

        int total = result.stream().mapToInt(c -> c.getPoints().size()).sum();
        if (total != 4) {
            throw new AssertionError("样本总数不正确");
        }

        System.out.println("基础自检通过");
    }
}
