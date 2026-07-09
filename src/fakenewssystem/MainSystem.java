package fakenewssystem;

import java.util.Scanner;

public class MainSystem {
    private Article[] masterArticles;
    private int globalArticleCount;

    private UserProfile[] users;
    private int userCount;

    private SourceHashTable fakeSourceTable;
    private ArticleTree searchTree;

    public MainSystem() {
        this.masterArticles = new Article[1000];
        this.globalArticleCount = 0;
        this.users = new UserProfile[100];
        this.userCount = 0;
        this.fakeSourceTable = new SourceHashTable();
        this.searchTree = new ArticleTree();

      
        registerUser("1001", "Hamza Khan");
        registerUser("1002", "Ali Raza");
        registerUser("1003", "Mehak Abbasi");
        registerUser("1004", "Sara Ahmed");
        registerUser("1005", "Bilal Tariq");
        registerUser("1006", "Ayesha Noor");
        registerUser("1007", "Usman Malik");
        registerUser("1008", "Fatima Iqbal");
    }

    public void registerUser(String id, String name) {
        if (userCount < users.length) {
            users[userCount++] = new UserProfile(id, name);
        }
    }

    public UserProfile findUser(String id) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].id.equals(id)) return users[i];
        }
        return null;
    }

    private int countUserArticles(HistoryNode node) {
        if (node == null) return 0;
        return 1 + countUserArticles(node.next);
    }

    private boolean isDuplicateId(String id) {
        for (int i = 0; i < globalArticleCount; i++) {
            if (masterArticles[i].id.equals(id)) return true;
        }
        return false;
    }

    public void submitArticle(String userId, String id, String title, String summary, String author, String source) {
        UserProfile user = findUser(userId);

        if (user == null) {
            System.out.println("Error: User not authenticated. User ID not found in system.");
            return;
        }

        if (countUserArticles(user.head) >= 20) {
            System.out.println("Error: User has reached maximum limit of 20 articles.");
            return;
        }

        if (globalArticleCount >= 1000) {
            System.out.println("Error: System database is full.");
            return;
        }

        if (isDuplicateId(id)) {
            System.out.println("Error: Article ID already exists.");
            return;
        }

        long timestamp = System.currentTimeMillis();
        Article newArticle = new Article(id, title, summary, author, source, timestamp);

        SourceNode sourceCheck = fakeSourceTable.searchSource(source);
        if (sourceCheck != null && sourceCheck.isFlagged) {
            newArticle.status = "SUSPICIOUS";
            System.out.println("Warning: This source is flagged as fake! Article marked as suspicious.");
        }

        masterArticles[globalArticleCount++] = newArticle;
        user.addArticleToHistory(newArticle);
        searchTree.insert(newArticle);

        int dangerousSubmissions = analyzeUserHistoryRecursive(user.head);
        if (dangerousSubmissions >= 3) {
            System.out.println("ALERT! User " + user.name + " is a repeat offender (" + dangerousSubmissions + " fake posts).");
        }

        System.out.println("Article submitted successfully.");
    }

    public int analyzeUserHistoryRecursive(HistoryNode node) {
        if (node == null) return 0;

        int currentWeight = 0;
        SourceNode sourceCheck = fakeSourceTable.searchSource(node.article.source);
        if (sourceCheck != null && sourceCheck.isFlagged) {
            currentWeight = 1;
            node.article.status = "SUSPICIOUS";
        }

        return currentWeight + analyzeUserHistoryRecursive(node.next);
    }

    public void reportSourceManually(String sourceName) {
        fakeSourceTable.reportSource(sourceName);
        System.out.println("Report added for source: " + sourceName);

        SourceNode check = fakeSourceTable.searchSource(sourceName);
        if (check != null && check.isFlagged) {
            for (int i = 0; i < globalArticleCount; i++) {
                if (masterArticles[i].source.equalsIgnoreCase(sourceName)) {
                    masterArticles[i].status = "SUSPICIOUS";
                }
            }
        }
    }

    public void searchArticle(String title) {
        Article result = searchTree.searchByTitle(title);
        if (result != null) {
            System.out.println("\n--- Article Found (BST Tree) ---");
            result.displayArticle();
        } else {
            System.out.println("No article found with this title.");
        }
    }

    public void viewFlaggedSourcesAndSuspiciousArticles() {
        fakeSourceTable.displayFlaggedSources();

        boolean found = false;
        System.out.println("\n=== ALL SUSPICIOUS / FLAGGED ARTICLES ===");
        for (int i = 0; i < globalArticleCount; i++) {
            if (masterArticles[i].status.equalsIgnoreCase("SUSPICIOUS")) {
                masterArticles[i].displayArticle();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No suspicious articles found in the system.");
        }
    }

    public void displayUserHistory(String userId) {
        UserProfile user = findUser(userId);
        if (user == null) {
            System.out.println("User not found.");
            return;
        }
        System.out.println("\n=== Submission History for: " + user.name + " ===");
        HistoryNode current = user.head;
        if (current == null) System.out.println("No submissions yet.");
        while (current != null) {
            current.article.displayArticle();
            current = current.next;
        }
    }

    public void viewSortedArticles(String sortBy) {
        if (globalArticleCount == 0) {
            System.out.println("No articles available to sort.");
            return;
        }

        Article[] tempArray = new Article[globalArticleCount];
        System.arraycopy(masterArticles, 0, tempArray, 0, globalArticleCount);

        mergeSort(tempArray, 0, globalArticleCount - 1, sortBy);

        System.out.println("\n=== Sorted Articles (" + sortBy.toUpperCase() + ") ===");
        for (Article article : tempArray) {
            article.displayArticle();
        }
    }

    private void mergeSort(Article[] arr, int left, int right, String sortBy) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(arr, left, mid, sortBy);
            mergeSort(arr, mid + 1, right, sortBy);
            merge(arr, left, mid, right, sortBy);
        }
    }

    private void merge(Article[] arr, int left, int mid, int right, String sortBy) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        Article[] L = new Article[n1];
        Article[] R = new Article[n2];

        System.arraycopy(arr, left, L, 0, n1);
        System.arraycopy(arr, mid + 1, R, 0, n2);

        int i = 0, j = 0, k = left;

        while (i < n1 && j < n2) {
            boolean condition = false;
            if (sortBy.equalsIgnoreCase("timestamp")) {
                condition = L[i].timestamp <= R[j].timestamp;
            } else if (sortBy.equalsIgnoreCase("source")) {
                condition = L[i].source.compareToIgnoreCase(R[j].source) <= 0;
            }

            if (condition) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < n1) { arr[k] = L[i]; i++; k++; }
        while (j < n2) { arr[k] = R[j]; j++; k++; }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MainSystem system = new MainSystem();

        System.out.println("=================================================");
        System.out.println("          FAKE NEWS DETECTION SYSTEM             ");
        System.out.println("=================================================");

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Submit News Article");
            System.out.println("2. Search Articles by Title (using BST)");
            System.out.println("3. View Sorted Articles (Merge Sort)");
            System.out.println("4. Report a Unreliable News Source");
            System.out.println("5. View Flagged Sources & Suspicious Articles");
            System.out.println("6. Analyze User Risk Profile (Recursive History Check)");
            System.out.println("7. Exit System");
            System.out.print("Select an option: ");

            int selection;
            try {
                selection = Integer.parseInt(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (selection) {
                case 1:
                    System.out.print("Enter User ID (e.g., 1001-1008): ");
                    String uid = scanner.nextLine();
                    System.out.print("Enter Article ID: ");
                    String aid = scanner.nextLine();
                    System.out.print("Enter Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter Summary: ");
                    String summary = scanner.nextLine();
                    System.out.print("Enter Author Name: ");
                    String author = scanner.nextLine();
                    System.out.print("Enter Source (e.g., news-buzz.com): ");
                    String source = scanner.nextLine();

                    system.submitArticle(uid, aid, title, summary, author, source);
                    break;

                case 2:
                    System.out.print("Enter exact title to search: ");
                    String searchTitle = scanner.nextLine();
                    system.searchArticle(searchTitle);
                    break;

                case 3:
                    System.out.print("Sort by [timestamp] or [source]: ");
                    String key = scanner.nextLine();
                    if (key.equalsIgnoreCase("timestamp") || key.equalsIgnoreCase("source")) {
                        system.viewSortedArticles(key);
                    } else {
                        System.out.println("Invalid sorting criteria.");
                    }
                    break;

                case 4:
                    System.out.print("Enter source name to report: ");
                    String reportSrc = scanner.nextLine();
                    system.reportSourceManually(reportSrc);
                    break;

                case 5:
                    system.viewFlaggedSourcesAndSuspiciousArticles();
                    break;

                case 6:
                    System.out.print("Enter User ID (e.g., 1001-1008): ");
                    String histUid = scanner.nextLine();
                    system.displayUserHistory(histUid);
                    break;

                case 7:
                    System.out.println("Exiting system. Goodbye!");
                    scanner.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid choice! Select between 1 and 7.");
            }
        }
    }
}