package fakenewssystem;

public class ArticleTree {
    private TreeNode root;

    public void insert(Article article) {
        root = insertRec(root, article);
    }

    private TreeNode insertRec(TreeNode root, Article article) {
        if (root == null) {
            root = new TreeNode(article);
            return root;
        }
        if (article.title.compareToIgnoreCase(root.article.title) < 0) {
            root.left = insertRec(root.left, article);
        } else {
            root.right = insertRec(root.right, article);
        }
        return root;
    }

    public Article searchByTitle(String title) {
        return searchRec(root, title);
    }

    private Article searchRec(TreeNode root, String title) {
        if (root == null || root.article.title.equalsIgnoreCase(title)) {
            return (root != null) ? root.article : null;
        }
        if (title.compareToIgnoreCase(root.article.title) < 0) {
            return searchRec(root.left, title);
        }
        return searchRec(root.right, title);
    }
}