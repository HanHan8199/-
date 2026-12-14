import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PointFileReader {
    public List<Point> read(String fileName) throws IOException, InvalidDataException {
        List<String> lines = Files.readAllLines(Path.of(fileName));
        List<Point> result = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split("[,\\s]+");

            if (parts.length != 2) {
                throw new InvalidDataException(
                    "第 " + (i + 1) + " 行格式错误，应为 x,y"
                );
            }

            try {
                double x = Double.parseDouble(parts[0]);
                double y = Double.parseDouble(parts[1]);
                result.add(new Point(x, y));
            } catch (NumberFormatException e) {
                throw new InvalidDataException(
                    "第 " + (i + 1) + " 行包含无法解析的数字"
                );
            }
        }

        if (result.isEmpty()) {
            throw new InvalidDataException("文件中没有有效数据");
        }

        return result;
    }
}
