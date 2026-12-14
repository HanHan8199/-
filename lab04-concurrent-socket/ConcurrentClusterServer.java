import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ConcurrentClusterServer {
    private static final int PORT = 8888;

    // 处理客户端连接的线程池
    private static final ExecutorService clientPool = new ThreadPoolExecutor(
            4,
            16,
            60L,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(100),
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println(">>> 聚类计算高并发服务器已启动，监听端口:" + PORT);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("[新连接接入] 来自:" + clientSocket.getRemoteSocketAddress());
            clientPool.execute(new ClientHandler(clientSocket));
        }
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    // 用于点集计算的专用计算线程池，固定4线程
    private static final ExecutorService computePool = Executors.newFixedThreadPool(4);

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

            writer.println("CONNECT_ACK: 欢迎连接聚类计算引擎，请输入点数据行(以 END 结束):");
            List<Point> points = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null && !line.equalsIgnoreCase("END")) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length == 2) {
                    double x = Double.parseDouble(parts[0]);
                    double y = Double.parseDouble(parts[1]);
                    points.add(new Point(-1, x, y));
                }
            }

            long start = System.currentTimeMillis();
            Point centroid = parallelComputeCentroid(points);
            long cost = System.currentTimeMillis() - start;

            writer.printf("RESULT: 成功计算 %d 个点，质心为 (%.2f, %.2f)，耗时 %d ms\n",
                    points.size(), centroid.getX(), centroid.getY(), cost);

        } catch (Exception e) {
            System.err.println("处理客户端通信异常:" + e.getMessage());
        }
    }

    // 使用Callable+Future分片并行计算全部点的质心
    private Point parallelComputeCentroid(List<Point> list) throws Exception {
        if (list.isEmpty()) {
            return new Point(0, 0, 0);
        }
        int total = list.size();
        int partSize = total / 4;

        List<Callable<double[]>> taskList = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            int from = i * partSize;
            int to;
            if (i == 3) {
                to = total;
            } else {
                to = (i + 1) * partSize;
            }
            List<Point> subSlice = list.subList(from, to);
            taskList.add(new PartialCentroidTask(subSlice));
        }

        List<Future<double[]>> futures = computePool.invokeAll(taskList);
        double sumAllX = 0;
        double sumAllY = 0;
        int totalCount = 0;

        for (Future<double[]> fu : futures) {
            double[] res = fu.get();
            sumAllX += res[0];
            sumAllY += res[1];
            totalCount += (int) res[2];
        }
        return new Point(-1, sumAllX / totalCount, sumAllY / totalCount);
    }
}