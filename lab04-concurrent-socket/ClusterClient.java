import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClusterClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8888;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
            BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            Scanner sc = new Scanner(System.in)) {

            // 打印服务端欢迎消息
            String ack = serverIn.readLine();
            System.out.println("服务端：" + ack);

            System.out.println("请输入点坐标，一行一组，输入 END 发送给服务器：");
            while (true) {
                String input = sc.nextLine();
                writer.println(input);
                if ("END".equalsIgnoreCase(input)) {
                    break;
                }
            }

            // 接收计算结果
            String result = serverIn.readLine();
            System.out.println("服务端返回：" + result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
