import java.util.ArrayList;
import java.util.List;

public class KMeans {
    private final int k;
    private final int maxIterations;
    private final DistanceMetric metric;
    private final List<Cluster> clusters = new ArrayList<>();

    public KMeans(int k, int maxIterations, DistanceMetric metric) {
        if (k <= 0) {
            throw new IllegalArgumentException("k 必须大于 0");
        }
        if (maxIterations <= 0) {
            throw new IllegalArgumentException("最大迭代次数必须大于 0");
        }

        this.k = k;
        this.maxIterations = maxIterations;
        this.metric = metric;
    }

    public List<Cluster> fit(List<Point> data) {
        if (data == null || data.size() < k) {
            throw new IllegalArgumentException("数据数量不能小于 k");
        }

        clusters.clear();

        // 用前 k 个点作为初始质心
        for (int i = 0; i < k; i++) {
            clusters.add(new Cluster(data.get(i)));
        }

        for (int iteration = 0; iteration < maxIterations; iteration++) {
            for (Cluster cluster : clusters) {
                cluster.clearPoints();
            }

            for (Point point : data) {
                int nearest = 0;
                double minDistance = Double.MAX_VALUE;

                for (int i = 0; i < clusters.size(); i++) {
                    double distance = metric.calculate(point, clusters.get(i).getCentroid());
                    if (distance < minDistance) {
                        minDistance = distance;
                        nearest = i;
                    }
                }

                clusters.get(nearest).addPoint(point);
            }

            boolean changed = false;

            for (Cluster cluster : clusters) {
                Point oldCentroid = cluster.getCentroid();
                Point newCentroid = cluster.updateCentroid();

                if (metric.calculate(oldCentroid, newCentroid) > 1e-9) {
                    changed = true;
                }
            }

            if (!changed) {
                break;
            }
        }

        return clusters;
    }

    public List<Cluster> getClusters() {
        return clusters;
    }
}