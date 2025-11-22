import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) throws IOException {
        try {
            String ip = args[0];
            int port = Integer.parseInt(args[1]);
            StringBuilder command = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                command.append(args[i] + "|");
            }

            Socket socket = new Socket(ip, port);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(command.toString().trim());
            
            String response;
            while ((response = in.readLine()) != null) {
                System.out.println(response);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NumberFormatException e) {
            throw new RuntimeException(e);
        }

    }
}