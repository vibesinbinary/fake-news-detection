package fakenewssystem;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Article {
    String id;
    String title;
    String summary;
    String author;
    String source;
    long timestamp;
    String status;

    public Article(String id, String title, String summary, String author, String source, long timestamp) {
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.author = author;
        this.source = source;
        this.timestamp = timestamp;
        this.status = "VERIFIED";
    }

    public void displayArticle() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String readableTime = formatter.format(new Date(timestamp));

        System.out.println("------------------------------------------------");
        System.out.println("ID: " + id + " | Status: [" + status + "]");
        System.out.println("Title: " + title);
        System.out.println("Author: " + author + " | Source: " + source + " | Time: " + readableTime);
        System.out.println("Summary: " + summary);
        System.out.println("------------------------------------------------");
    }
}