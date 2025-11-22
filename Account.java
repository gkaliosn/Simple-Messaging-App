import java.util.ArrayList;

class Account {
    String username;
    int authToken;
    ArrayList<Message> messageBox;

    public Account(String username, int authToken) {
        this.username = username;
        this.authToken = authToken;
        messageBox = new ArrayList<>();
    }
}