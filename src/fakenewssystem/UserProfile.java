package fakenewssystem;

public class UserProfile {
    String id;
    String name;
    HistoryNode head;

    public UserProfile(String id, String name) {
        this.id = id;
        this.name = name;
        this.head = null;
    }

    public void addArticleToHistory(Article article) {
        HistoryNode newNode = new HistoryNode(article);
        if (head == null) {
            head = newNode;
        } else {
            HistoryNode temp = head;
            while (temp.next != null) {
                temp = temp.next;
            }
            temp.next = newNode;
        }
    }
}