import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

class Point implements Serializable{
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
    public String toString(){
        return String.format("(%.2f,%.2f)",x,y);
    }
}

//并行分片任务
class PartialCentroidTask implements Callable<double[]>{
    private List<Point> slice;
    public PartialCentroidTask(List<Point> slice){
        this.slice=slice;
    }
    @Override
    public double[] call() {
        double sumX=0,sumY=0;
        for(Point p:slice){
            sumX += p.getX();
            sumY += p.getY();
        }
        return new double[]{sumX,sumY,slice.size()};
    }
}

//客户端处理器
class ClientHandler implements Runnable{
    private Socket socket;
    private static final ExecutorService computePool = Executors.newFixedThreadPool(4);

    public ClientHandler(Socket socket){
        this.socket=socket;
    }

    @Override
    public void run() {
        try(BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter pw = new PrintWriter(socket.getOutputStream(),true)){

            pw.println("CONNECT_ACK:欢迎连接聚类计算引擎，请输入点数据行(以 END 结束):");
            List<Point> points = new ArrayList<>();
            String line;
            while((line=br.readLine())!=null && !line.equalsIgnoreCase("END")){
                line = line.trim();
                String[] parts = line.split("\\s+");
                if(parts.length==2){
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    points.add(new Point(-1,x,y));
                }
            }

            long start = System.currentTimeMillis();
            Point centroid = parallelComputeCentroid(points);
            long cost = System.currentTimeMillis()-start;
            pw.printf("RESULT:成功计算 %d 个点，质心为 %s，耗时 %d ms%n",
                    points.size(),centroid,cost);
        }catch (Exception e){
            System.err.println("客户端处理异常："+e.getMessage());
        }
    }

    private Point parallelComputeCentroid(List<Point> list) throws Exception{
        if(list.isEmpty()) return new Point(0,0,0);
        //切分成4片
        int part = (list.size()+3)/4;
        List<List<Point>> slices = new ArrayList<>();
        for(int i=0;i<4;i++){
            int from = i*part;
            int to = Math.min((i+1)*part, list.size());
            slices.add(list.subList(from,to));
        }
        List<Future<double[]>> futures = new ArrayList<>();
        for(List<Point> sl:slices){
            futures.add(computePool.submit(new PartialCentroidTask(sl)));
        }
        double totalX=0,totalY=0;
        int totalCnt=0;
        for(Future<double[]> f:futures){
            double[] res = f.get();
            totalX += res[0];
            totalY += res[1];
            totalCnt += (int)res[2];
        }
        return new Point(0, totalX/totalCnt, totalY/totalCnt);
    }
}

//并发服务器
class ConcurrentClusterServer{
    private static final int PORT=8888;
    private static final ExecutorService clientPool = new ThreadPoolExecutor(
            4,16,60L, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(100),
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println(">>>聚类计算高并发服务器已启动，监听端口:"+PORT);
        while(true){
            Socket clientSocket = serverSocket.accept();
            System.out.println("[新连接接入] "+clientSocket.getRemoteSocketAddress());
            clientPool.execute(new ClientHandler(clientSocket));
        }
    }
}

//简易客户端，main运行
class ClusterClient{
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("127.0.0.1",8888);
        BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(),true);
        Scanner sc = new Scanner(System.in);
        String resp;
        while((resp=serverIn.readLine())!=null){
            System.out.println("服务端："+resp);
            if(resp.startsWith("RESULT")) break;
            String userInput = sc.nextLine();
            out.println(userInput);
            if(userInput.equalsIgnoreCase("END")) break;
        }
        sc.close();
        socket.close();
    }
}

//实验四总入口：启动服务
public class Lab04_ConcurrentSocket {
    public static void main(String[] args) throws IOException {
        ConcurrentClusterServer.main(new String[]{});
    }
}
