package fakenewssystem;

public class SourceNode {
    String sourceName;
    int reportCount;
    boolean isFlagged;
    SourceNode next;

    public SourceNode(String sourceName) {
        this.sourceName = sourceName;
        this.reportCount = 1;
        this.isFlagged = false;
        this.next = null;
    }
}