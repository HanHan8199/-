import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

interface DistanceMetric {
    double calculate(Point p1, Point p2);
}

class EuclideanDistance implements DistanceMetric {
    @Override
    public double calculate(Point p1, Point p2) {
        double dx = p1.x - p2.x;
        double dy = p1.y - p2.y;
        return Math.sqrt(dx * dx + dy * dy);
    }
}

class Point {
    int id;
    double x, y;

    public Point(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return String.format("Point{x=%.2f, y=%.2f}", x, y);
    }
}

public class Lab01_KMeansOOP {

    public static List<Point> loadPoints(String fileName) throws Exception {
        List<Point> list = new ArrayList<>();
        File f = new File(fileName);
        Scanner sc = new Scanner(f);
        int id = 0;
        while (sc.hasNextDouble()) {
            double x = sc.nextDouble();
            double y = sc.nextDouble();
            list.add(new Point(id++, x, y));
        }
        sc.close();
        return list;
    }

    public static void kmeans(List<Point> pts, int K, int maxIter, double tol, DistanceMetric dist) {
        int n = pts.size();
        List<Point> centroids = new ArrayList<>();

        for (int i = 0; i < K; i++) {
            centroids.add(new Point(-1, pts.get(i).x, pts.get(i).y));
        }

        int[] clusterId = new int[n];

        for (int iter = 0; iter < maxIter; iter++) {
            
            for (int i = 0; i < n; i++) {
                Point p = pts.get(i);
                int best = 0;
                double minD = dist.calculate(p, centroids.get(0));
                for (int c = 1; c < K; c++) {
                    double d = dist.calculate(p, centroids.get(c));
                    if (d < minD) {
                        minD = d;
                        best = c;
                    }
                }
                clusterId[i] = best;
            }

            boolean converged = true;
            for (int c = 0; c < K; c++) {
                double sumX = 0, sumY = 0;
                int cnt = 0;
                for (int i = 0; i < n; i++) {
                    if (clusterId[i] == c) {
                        sumX += pts.get(i).x;
                        sumY += pts.get(i).y;
                        cnt++;
                    }
                }
                if (cnt == 0) continue;
                double nx = sumX / cnt;
                double ny = sumY / cnt;
                Point old = centroids.get(c);
                if (Math.hypot(nx - old.x, ny - old.y) > tol) {
                    converged = false;
                }
                old.x = nx;
                old.y = ny;
            }
            if (converged) break;
        }

        for (int c = 0; c < K; c++) {
            System.out.print("簇" + (c + 1) + ": centroid:" + centroids.get(c));
            System.out.print(" members:[");
            boolean first = true;
            for (int i = 0; i < n; i++) {
                if (clusterId[i] == c) {
                    if (!first) System.out.print(", ");
                    first = false;
                    System.out.print(pts.get(i));
                }
            }
            System.out.println("]");
        }
    }

    public static void main(String[] args) throws Exception {
        List<Point> pts = loadPoints("input_points.txt");
        int K = 2;
        int maxIter = 100;
        double tol = 1e-4;
        System.out.println("====欧氏距离 Kmeans====");
        kmeans(pts, K, maxIter, tol, new EuclideanDistance());
    }
}
