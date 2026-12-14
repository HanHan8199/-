import java.io.Serializable;
import java.util.Objects;

public class Point implements Comparable<Point>, Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private double x;
    private double y;

    public Point(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Point point = (Point) o;
        return Math.abs(point.x - x) < 1e-6 && Math.abs(point.y - y) < 1e-6;
    }

    @Override
    public int hashCode() {
        return Objects.hash(Math.round(x * 10000), Math.round(y * 10000));
    }

    @Override
    public int compareTo(Point other) {
        double d1 = this.x * this.x + this.y * this.y;
        double d2 = other.x * other.x + other.y * other.y;
        return Double.compare(d1, d2);
    }

    @Override
    public String toString() {
        return String.format("Point{x=%.2f, y=%.2f}", x, y);
    }
}

