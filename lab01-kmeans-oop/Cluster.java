import java.util.ArrayList;
import java.util.List;

public class Cluster {
    private final List<Point> points = new ArrayList<>();
    private Point centroid;

    public Cluster(Point centroid) {
        this.centroid = centroid;
    }

    public void addPoint(Point point) {
        points.add(point);
    }

    public void clearPoints() {
        points.clear();
    }

    public List<Point> getPoints() {
        return new ArrayList<>(points);
    }

    public Point getCentroid() {
        return centroid;
    }

    public Point updateCentroid() {
        if (points.isEmpty()) {
            throw new IllegalStateException("簇为空，无法计算质心");
        }

        double sumX = 0;
        double sumY = 0;

        for (Point p : points) {
            sumX += p.getX();
            sumY += p.getY();
        }

        centroid = new Point(sumX / points.size(), sumY / points.size());
        return centroid;
    }
}