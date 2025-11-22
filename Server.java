import java.io.*;
import java.net.*;
import java.util.HashMap;

public class Server {
    private static HashMap<String, Account> accounts = new HashMap<>();
    private static int tokenCounter = 1000;
    private static int messageId = 1;

    public static void main(String[] args) throws IOException {

        int port = Integer.parseInt(args[0]);
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Server started on port " + port);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(new ClientHandler(clientSocket)).start();
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                String input = in.readLine();
                String[] parts = input.split("\\|");
                int functionId = Integer.parseInt(parts[0]);
                System.out.println(parts[1]);

                switch (functionId) {
                    case 1 -> createAccount(out, parts[1]);
                    case 2 -> showAccounts(out, Integer.parseInt(parts[1]));
                    case 3 -> sendMessage(out, Integer.parseInt(parts[1]), parts[2], parts[3]);
                    case 4 -> showInbox(out, Integer.parseInt(parts[1]));
                    case 5 -> readMessage(out, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    case 6 -> deleteMessage(out, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    default -> out.println("Invalid Function ID");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void createAccount(PrintWriter out, String username) {
            if (!username.matches("[a-zA-Z0-9-]+")) {
                out.println("Invalid Username");
                return;
            }
            if (accounts.containsKey(username)) {
                out.println("Sorry, the user already exists");
                return;
            }
            int token = tokenCounter++;
            accounts.put(username, new Account(username, token));
            out.println(token);
        }

        private void showAccounts(PrintWriter out, int authToken) {
            Account account = findAccount(authToken);
            if (account == null) {
                out.println("Invalid Auth Token");
                return;
            }
            int counter = 1;
            for (String username : accounts.keySet()) {
                out.println(counter++ + ". " + username);
            }
        }

        private void sendMessage(PrintWriter out, int authToken, String recipient, String message) {
            Account senderAccount = findAccount(authToken);
            if (senderAccount == null) {
                out.println("Invalid Auth Token");
                return;
            }
            Account recipientAccount = accounts.get(recipient);
            if (recipientAccount == null) {
                out.println("User does not exist");
                return;
            }
            recipientAccount.messageBox.add(new Message(senderAccount.username, recipient, message, messageId++));
            out.println("OK");
        }

        private void showInbox(PrintWriter out, int authToken) {
            Account account = findAccount(authToken);
            if (account == null) {
                out.println("Invalid Auth Token");
                return;
            }
            for (Message message : account.messageBox) {
                out.print(message.id + ". from: " + message.sender);
                if (!message.isRead) {
                    out.print("*");
                }
                out.print("\n");
            }
        }

        private void readMessage(PrintWriter out, int authToken, int messageId) {
            boolean found = false;
            Account account = findAccount(authToken);
            if (account == null) {
                out.println("Invalid Auth Token");
                return;
            }
            for (Message message : account.messageBox) {
                if (message.id == messageId) {
                    message.isRead = true;
                    out.println("(" + message.sender + ") " + message.body);
                    found = true;
                }
            }
            if (!found)
                out.println("Message ID does not exist");
        }

        private void deleteMessage(PrintWriter out, int authToken, int messageId) {
            boolean found = false;
            Account account = findAccount(authToken);
            if (account == null) {
                out.println("Invalid Auth Token");
                return;
            }
            for (Message message : account.messageBox) {
                if (message.id == messageId) {
                    account.messageBox.remove(message);
                    out.println("OK");
                    found = true;
                }
            }
            if (!found)
                out.println("Message ID does not exist");
        }
    }

    private static Account findAccount(int authToken) {
        for (Account account : accounts.values()) {
            if (account.authToken == authToken) {
                return account;
            }
        }
        return null;
    }
}
