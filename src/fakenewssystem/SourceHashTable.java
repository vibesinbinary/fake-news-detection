package fakenewssystem;

public class SourceHashTable {
    private static final int SIZE = 47;
    private SourceNode[] buckets;

    public SourceHashTable() {
        buckets = new SourceNode[SIZE];
    }

    private int hash(String key) {
        int hashVal = 0;
        for (int i = 0; i < key.length(); i++) {
            hashVal = (17 * hashVal + key.charAt(i)) % SIZE;
        }
        return Math.abs(hashVal);
    }

    public void reportSource(String sourceName) {
        int index = hash(sourceName);
        SourceNode head = buckets[index];

        while (head != null) {
            if (head.sourceName.equalsIgnoreCase(sourceName)) {
                head.reportCount++;
                if (head.reportCount >= 5) {
                    head.isFlagged = true;
                }
                return;
            }
            head = head.next;
        }

        SourceNode newNode = new SourceNode(sourceName);
        if (newNode.reportCount > 5) {
            newNode.isFlagged = true;
        }
        newNode.next = buckets[index];
        buckets[index] = newNode;
    }

    public SourceNode searchSource(String sourceName) {
        int index = hash(sourceName);
        SourceNode head = buckets[index];
        while (head != null) {
            if (head.sourceName.equalsIgnoreCase(sourceName)) {
                return head;
            }
            head = head.next;
        }
        return null;
    }

    public void displayFlaggedSources() {
        boolean found = false;
        System.out.println("\n=== FLAGGED FAKE NEWS SOURCES ===");
        for (int i = 0; i < SIZE; i++) {
            SourceNode temp = buckets[i];
            while (temp != null) {
                if (temp.isFlagged) {
                    System.out.println("Source: " + temp.sourceName + " | Total Reports: " + temp.reportCount);
                    found = true;
                }
                temp = temp.next;
            }
        }
        if (!found) {
            System.out.println("No sources flagged yet.");
        }
    }
}