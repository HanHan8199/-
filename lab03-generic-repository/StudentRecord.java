import java.io.Serializable;

public class StudentRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String stuId;
    private String name;
    private double score;

    public StudentRecord(String stuId, String name, double score) {
        this.stuId = stuId;
        this.name = name;
        this.score = score;
    }

    public String getStuId() { return stuId; }
    public String getName() { return name; }
    public double getScore() { return score; }

    @Override
    public String toString() {
        return "StudentRecord{id='" + stuId + "', name='" + name + "', score=" + score + "}";
    }
}
