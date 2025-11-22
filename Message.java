
class Message {
    boolean isRead;
    String sender;
    String receiver;
    String body;
    int id;

    public Message(String sender, String receiver, String body, int id) {
        this.isRead = false;
        this.sender = sender;
        this.receiver = receiver;
        this.body = body;
        this.id = id;
    }
}