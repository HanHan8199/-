import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

class CorruptedDataException extends Exception{
    private int lineNumber;
    public CorruptedDataException(int line, String msg){
        super("第 "+line+" 行数据解析失败: "+msg);
        lineNumber=line;
    }
    public int getLineNumber(){return lineNumber;}
}

class OutOfRangeException extends Exception{
    private int lineNumber;
    public OutOfRangeException(int line,String msg){
        super("第"+line+"行坐标越界："+msg);
        lineNumber=line;
    }
    public int getLineNumber(){return lineNumber;}
}

class Point implements Comparable<Point>{
    private int id;
    private double x,y;
    public Point(int id,double x,double y){
        this.id=id;
        this.x=x;
        this.y=y;
    }
    public double getX(){return x;}
    public double getY(){return y;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Point point = (Point) o;
        return Math.abs(point.x - x) <1e-6 && Math.abs(point.y - y)<1e-6;
    }

    @Override
    public int hashCode() {
        return Objects.hash(Math.round(x*10000), Math.round(y*10000));
    }

    @Override
    public int compareTo(Point other) {
        double d1 = x*x+y*y;
        double d2 = other.x*other.x + other.y*other.y;
        return Double.compare(d1,d2);
    }

    @Override
    public String toString(){
        return String.format("Point{x=%.2f,y=%.2f}",x,y);
    }
}

class RobustDatasetCleaner{
    private static final double MIN=-1000;
    private static final double MAX=1000;

    public static Set<Point> cleanAndLoad(String path){
        Set<Point> valid = new HashSet<>();
        File file = new File(path);
        int lineNum=0;
        try(BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;
            while((line=br.readLine())!=null){
                lineNum++;
                line = line.trim();
                if(line.isEmpty()) continue;
                try {
                    Point p = parse(lineNum, line);
                    valid.add(p);
                }catch (CorruptedDataException | OutOfRangeException e){
                    System.err.println("[警告] "+e.getMessage()+" ->已跳过");
                }
            }
        }catch (IOException e){
            System.err.println("[致命错误] 文件访问失败:"+e.getMessage());
        }
        return valid;
    }

    private static Point parse(int lineNum,String line) throws CorruptedDataException, OutOfRangeException{
        String[] parts = line.split("\\s+");
        if(parts.length!=2) throw new CorruptedDataException(lineNum,"字段数量错误");
        double x,y;
        try{
            x = Double.parseDouble(parts[0]);
            y = Double.parseDouble(parts[1]);
        }catch (NumberFormatException ex){
            throw new CorruptedDataException(lineNum,"非数字");
        }
        if(x<MIN||x>MAX||y<MIN||y>MAX){
            throw new OutOfRangeException(lineNum,"x="+x+",y="+y);
        }
        return new Point(-1,x,y);
    }

    public static Map<String,List<Point>> groupByQuadrant(Set<Point> set){
        Map<String,List<Point>> map = new HashMap<>();
        map.put("Q1",new ArrayList<>());
        map.put("Q2",new ArrayList<>());
        map.put("Q3",new ArrayList<>());
        map.put("Q4",new ArrayList<>());
        for(Point p:set){
            double x=p.getX(),y=p.getY();
            if(x>0&&y>0) map.get("Q1").add(p);
            else if(x<0&&y>0) map.get("Q2").add(p);
            else if(x<0&&y<0) map.get("Q3").add(p);
            else if(x>0&&y<0) map.get("Q4").add(p);
        }
        return map;
    }
}

public class Lab02_RobustCollection {
    public static void main(String[] args) {
        Set<Point> pointSet = RobustDatasetCleaner.cleanAndLoad("corrupted_points.txt");
        System.out.println("清洗后有效点数量："+pointSet.size());
        for(Point p:pointSet) System.out.println(p);

        Map<String,List<Point>> quadMap = RobustDatasetCleaner.groupByQuadrant(pointSet);
        for(Map.Entry<String,List<Point>> entry: quadMap.entrySet()){
            String key = entry.getKey();
            List<Point> list = entry.getValue();
            //X降序
            list.sort((o1,o2)->Double.compare(o2.getX(),o1.getX()));
            System.out.println("\n象限"+key+"(X降序): "+list);
        }
    }
}