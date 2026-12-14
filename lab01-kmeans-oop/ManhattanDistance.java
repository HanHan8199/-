public class ManhattanDistance implements DistanceMetric {
    @Override
    public double calculate(Point a, Point b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }
}