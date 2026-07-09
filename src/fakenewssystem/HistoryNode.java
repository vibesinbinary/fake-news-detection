package fakenewssystem;

public class HistoryNode {
    Article article;
    HistoryNode next;

    public HistoryNode(Article article) {
        this.article = article;
        this.next = null;
    }
}