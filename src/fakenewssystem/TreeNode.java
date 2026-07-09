package fakenewssystem;

public class TreeNode {
    Article article;
    TreeNode left, right;

    public TreeNode(Article article) {
        this.article = article;
        this.left = this.right = null;
    }
}