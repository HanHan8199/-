import java.util.List;
import java.util.concurrent.Callable;

public class PartialCentroidTask implements Callable<double[]> {
    private List<Point> slice;

    public PartialCentroidTask(List<Point> slice) {
        this.slice = slice;
    }

    @Override
    public double[] call() {
        double sumX = 0, sumY = 0;
        for (Point p : slice) {
            sumX += p.getX();
            sumY += p.getY();
        }
        // 返回 [sumX, sumY, count]
        return new double[]{sumX, sumY, slice.size()};
    }
}