package fakenewssystem;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.application.Platform;
import java.io.OutputStream;
import java.io.PrintStream;

public class MainGUI extends Application {

    private MainSystem system = new MainSystem();
    private TextArea logArea = new TextArea();

   
    private static final String BG_DARK    = "#181A22";
    private static final String BG_PANEL   = "#21232F";
    private static final String BG_FIELD   = "#2A2C3A";
    private static final String TEXT_WHITE = "#F2F2F7";
    private static final String TEXT_MUTED = "#9396AB";
    private static final String ACCENT     = "#6366F1";
    private static final String BORDER     = "#34374A";

    
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Fake News Detection System - Advanced Dashboard");

        VBox root = new VBox();
        root.setStyle("-fx-background-color: " + BG_DARK + ";");

       
        Label headerLabel = new Label("FAKE NEWS DETECTION SYSTEM");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        headerLabel.setTextFill(Color.WHITE);

        Label subHeader = new Label("Advanced monitoring & verification dashboard");
        subHeader.setFont(Font.font("Segoe UI", 12));
        subHeader.setTextFill(Color.web("#C7C9E0"));

        VBox headerBox = new VBox(4, headerLabel, subHeader);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));
        headerBox.setStyle("-fx-background-color: " + ACCENT + ";");

       
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        Tab submitTab = new Tab("Submit Article", scrollWrap(createSubmitForm()));
        Tab sourceTab = new Tab("Source Management", scrollWrap(createSourceForm()));
        Tab historyTab = new Tab("View History & Sorting", scrollWrap(createHistoryForm()));
        tabPane.getTabs().addAll(submitTab, sourceTab, historyTab);

        
        Label logTitle = new Label("Detailed System Logs");
        logTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        logTitle.setTextFill(Color.web(TEXT_MUTED));

        logArea.setEditable(false);
        logArea.setPrefHeight(110);
        logArea.setStyle(
            "-fx-control-inner-background: #0B0C12;" +
            "-fx-text-fill: #4ADE80;" +
            "-fx-font-family: 'Consolas';" +
            "-fx-font-size: 12px;"
        );
        logArea.setText(">> System Initialized. Pre-loaded Users (1001-1008) are ready.\n");

        
        OutputStream guiOutputStream = new OutputStream() {
            private StringBuilder buffer = new StringBuilder();

            @Override
            public void write(int b) {
                char c = (char) b;
                if (c == '\n') {
                    String line = buffer.toString();
                    buffer.setLength(0);
                    Platform.runLater(() -> logArea.appendText(line + "\n"));
                } else {
                    buffer.append(c);
                }
            }
        };
        PrintStream guiPrintStream = new PrintStream(guiOutputStream, true);
        System.setOut(guiPrintStream);

        VBox bottomBox = new VBox(6, logTitle, logArea);
        bottomBox.setPadding(new Insets(12, 16, 16, 16));
        bottomBox.setStyle("-fx-background-color: " + BG_DARK + ";");

        root.getChildren().addAll(headerBox, tabPane, bottomBox);

        Scene scene = new Scene(root, 820, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private ScrollPane scrollWrap(VBox content) {
        content.setStyle("-fx-background-color: " + BG_DARK + ";");
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: " + BG_DARK + "; -fx-background-color: " + BG_DARK + ";");
        return sp;
    }

   
    private VBox card(String title) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));
        box.setStyle(
            "-fx-background-color: " + BG_PANEL + ";" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 1;"
        );
        if (title != null) {
            Label lbl = new Label(title);
            lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            lbl.setTextFill(Color.web(TEXT_WHITE));
            box.getChildren().add(lbl);
        }
        return box;
    }

    private Label fieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Segoe UI", 12));
        lbl.setTextFill(Color.web(TEXT_MUTED));
        return lbl;
    }

    private void styleField(TextField tf) {
        tf.setStyle(
            "-fx-background-color: " + BG_FIELD + ";" +
            "-fx-text-fill: " + TEXT_WHITE + ";" +
            "-fx-prompt-text-fill: #6A6D85;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8;" +
            "-fx-font-size: 13px;"
        );
        tf.setMaxWidth(Double.MAX_VALUE);
    }

    private void styleButton(Button btn, String hex) {
        btn.setStyle(
            "-fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;" +
            "-fx-padding: 10 20 10 20; -fx-cursor: hand; -fx-background-color: " + hex + ";"
        );
        btn.setOnMouseEntered(e -> btn.setOpacity(0.85));
        btn.setOnMouseExited(e -> btn.setOpacity(1.0));
    }

    private VBox fieldGroup(String label, TextField field) {
        styleField(field);
        VBox vb = new VBox(4, fieldLabel(label), field);
        return vb;
    }

   
    private VBox createSubmitForm() {
        VBox wrapper = new VBox(16);
        wrapper.setPadding(new Insets(20));

        VBox cardBox = card("Submit a New Article");

        TextField txtUid = new TextField(); txtUid.setPromptText("e.g., 1003");
        TextField txtAid = new TextField(); txtAid.setPromptText("e.g., A99");
        TextField txtTitle = new TextField();
        TextField txtSummary = new TextField();
        TextField txtAuthor = new TextField();
        TextField txtSource = new TextField(); txtSource.setPromptText("e.g., geo.news");

        Label lblStatus = new Label();
        lblStatus.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        lblStatus.setWrapText(true);

        Button btnSubmit = new Button("Submit Article");
        styleButton(btnSubmit, ACCENT);

        cardBox.getChildren().addAll(
            fieldGroup("User ID:", txtUid),
            fieldGroup("Article ID:", txtAid),
            fieldGroup("Title:", txtTitle),
            fieldGroup("Summary:", txtSummary),
            fieldGroup("Author Name:", txtAuthor),
            fieldGroup("Source Website:", txtSource),
            btnSubmit,
            lblStatus
        );

        TextField[] allFields = {txtUid, txtAid, txtTitle, txtSummary, txtAuthor, txtSource};

        Runnable triggerSubmission = () -> {
            String uid = txtUid.getText().trim();
            String aid = txtAid.getText().trim();
            String title = txtTitle.getText().trim();
            String summary = txtSummary.getText().trim();
            String author = txtAuthor.getText().trim();
            String source = txtSource.getText().trim();

            if (uid.isEmpty() || aid.isEmpty() || title.isEmpty() || source.isEmpty()) {
                lblStatus.setTextFill(Color.web("#F87171"));
                lblStatus.setText("Error: Mandatory fields cannot be empty!");
                return;
            }

            if (system.findUser(uid) == null) {
                lblStatus.setTextFill(Color.web("#F87171"));
                lblStatus.setText("Error: User ID " + uid + " not authenticated!");
                return;
            }

            system.submitArticle(uid, aid, title, summary, author, source);

            lblStatus.setTextFill(Color.web("#4ADE80"));
            lblStatus.setText("Article '" + aid + "' Submitted Successfully!");
            logArea.appendText(">> Successfully processed submission for User " + uid + "\n");

            txtAid.clear(); txtTitle.clear(); txtSummary.clear(); txtAuthor.clear(); txtSource.clear();
        };

        btnSubmit.setOnAction(e -> triggerSubmission.run());
        for (TextField f : allFields) {
            f.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) triggerSubmission.run();
            });
        }

        wrapper.getChildren().add(cardBox);
        return wrapper;
    }

    
    private VBox createSourceForm() {
        VBox wrapper = new VBox(16);
        wrapper.setPadding(new Insets(20));

        VBox reportCard = card("Report an Unreliable / Fake Media Source");
        TextField txtReportSrc = new TextField();
        txtReportSrc.setPromptText("e.g., fake-buzz.com");
        styleField(txtReportSrc);

        Button btnReport = new Button("Report Source");
        styleButton(btnReport, "#DC2626");

        Label lblSourceStatus = new Label();
        lblSourceStatus.setStyle("-fx-font-weight: bold;");
        lblSourceStatus.setWrapText(true);

        Runnable triggerReport = () -> {
            String src = txtReportSrc.getText().trim();
            if (!src.isEmpty()) {
                system.reportSourceManually(src);
                lblSourceStatus.setTextFill(Color.web("#4ADE80"));
                lblSourceStatus.setText("Report registered for: " + src);
                logArea.appendText(">> Reported source '" + src + "' registered.\n");
                txtReportSrc.clear();
            } else {
                lblSourceStatus.setTextFill(Color.web("#F87171"));
                lblSourceStatus.setText("Please enter a valid source domain.");
            }
        };

        btnReport.setOnAction(e -> triggerReport.run());
        txtReportSrc.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) triggerReport.run();
        });

        reportCard.getChildren().addAll(
            fieldGroup("Source Domain:", txtReportSrc),
            btnReport,
            lblSourceStatus
        );

        VBox checkCard = card("Global Integrity Check");
        Button btnViewAll = new Button("View Flagged Sources & Suspicious Articles");
        styleButton(btnViewAll, "#EA580C");
        btnViewAll.setOnAction(e -> {
            logArea.appendText("\n--- Querying Flagged Database (Check Main IDE Console Window) ---\n");
            system.viewFlaggedSourcesAndSuspiciousArticles();
        });
        checkCard.getChildren().add(btnViewAll);

        wrapper.getChildren().addAll(reportCard, checkCard);
        return wrapper;
    }

    
    private VBox createHistoryForm() {
        VBox wrapper = new VBox(16);
        wrapper.setPadding(new Insets(20));

        VBox histCard = card("Trace Linked List Submissions");
        TextField txtHistUid = new TextField();
        txtHistUid.setPromptText("e.g., 1003");
        styleField(txtHistUid);

        Button btnViewHist = new Button("View User History");
        styleButton(btnViewHist, "#2563EB");

        Label lblHistStatus = new Label();
        lblHistStatus.setStyle("-fx-font-weight: bold;");
        lblHistStatus.setWrapText(true);

        Runnable triggerHistory = () -> {
            String uid = txtHistUid.getText().trim();
            if (!uid.isEmpty()) {
                if (system.findUser(uid) == null) {
                    lblHistStatus.setTextFill(Color.web("#F87171"));
                    lblHistStatus.setText("Error: User ID not found.");
                } else {
                    lblHistStatus.setTextFill(Color.web("#4ADE80"));
                    lblHistStatus.setText("History printed to console for User " + uid);
                    system.displayUserHistory(uid);
                }
            }
        };

        btnViewHist.setOnAction(e -> triggerHistory.run());
        txtHistUid.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) triggerHistory.run();
        });

        histCard.getChildren().addAll(
            fieldGroup("User ID:", txtHistUid),
            btnViewHist,
            lblHistStatus
        );

        VBox sortCard = card("Execute Sorting Algorithms");
        Button btnSortTime = new Button("Sort by Time (Merge Sort)");
        Button btnSortSrc = new Button("Sort by Source (Merge Sort)");
        styleButton(btnSortTime, "#7C3AED");
        styleButton(btnSortSrc, "#D97706");

        HBox sortBox = new HBox(12, btnSortTime, btnSortSrc);

        btnSortTime.setOnAction(e -> {
            logArea.appendText("\n--- Merge Sort Activated: Sorted by Timestamp (Check Console) ---\n");
            system.viewSortedArticles("timestamp");
        });

        btnSortSrc.setOnAction(e -> {
            logArea.appendText("\n--- Merge Sort Activated: Sorted by Source Alphabetically (Check Console) ---\n");
            system.viewSortedArticles("source");
        });

        sortCard.getChildren().add(sortBox);

        wrapper.getChildren().addAll(histCard, sortCard);
        return wrapper;
    }

    public static void main(String[] args) {
        launch(args);
    }
}