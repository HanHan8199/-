import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class RobustDatasetCleaner {

    private static Point parseLine(int lineNum, String line) throws CorruptedDataException, OutOfRangeException {
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 2) {
            throw new CorruptedDataException(lineNum, "坐标数量不对，需要x y两个数值");
        }
        double x, y;
        try {
            x = Double.parseDouble(parts[0]);
            y = Double.parseDouble(parts[1]);
        } catch (NumberFormatException e) {
            throw new CorruptedDataException(lineNum, "不是合法数字");
        }
        if (x < -1000 || x > 1000 || y < -1000 || y > 1000) {
            throw new OutOfRangeException(lineNum, String.format("x=%.2f y=%.2f", x, y));
        }
        return new Point(-1, x, y);
    }

    public static Set<Point> cleanAndLoad(String path) {
        Set<Point> validPoints = new HashSet<>();
        File file = new File(path);
        int lineNum = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    Point p = parseLine(lineNum, line);
                    validPoints.add(p);
                } catch (CorruptedDataException | OutOfRangeException e) {
                    System.err.println("[警告] " + e.getMessage() + " -> 已自动隔离跳过");
                }
            }
        } catch (IOException e) {
            System.err.println("[致命错误] 文件访问失败: " + e.getMessage());
        }
        return validPoints;
    }
}
