package com.example.vermillion;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReviewsView {

    private final Stage stage;
    private final String login;

    public ReviewsView(Stage parentStage, String login) {
        this.stage = new Stage();
        this.login = login;
        stage.initOwner(parentStage);
        stage.setTitle("Мои отзывы - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Мои отзывы о мастерах");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 20;");
        root.setTop(titleLabel);

        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f9f6f2;");
        root.setCenter(scrollPane);

        loadReviews(container);

        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
    }

    private void loadReviews(VBox container) {
        int clientId = DatabaseHelper.getClientIdByLogin(login);
        if (clientId == -1) return;

        String sql = "SELECT Отзывы.Код, Отзывы.Оценка, Отзывы.Комментарий, Отзывы.ДатаОтзыва, " +
                "Мастера.Имя as masterName " +
                "FROM Отзывы " +
                "JOIN Мастера ON Отзывы.КодМастера = Мастера.Код " +
                "WHERE Отзывы.КодКлиента = ?";

        try (Connection conn = DatabaseHelper.getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            boolean hasReviews = false;
            while (rs.next()) {
                hasReviews = true;
                VBox card = createReviewCard(
                        rs.getString("masterName"),
                        rs.getInt("Оценка"),
                        rs.getString("Комментарий"),
                        rs.getString("ДатаОтзыва")
                );
                container.getChildren().add(card);
            }

            if (!hasReviews) {
                Label emptyLabel = new Label("У вас пока нет отзывов");
                emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #aa9a8a;");
                container.getChildren().add(emptyLabel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private VBox createReviewCard(String masterName, int rating, String comment, String date) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));
        card.setMaxWidth(600);

        Label masterLabel = new Label("Мастер: " + masterName);
        masterLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label ratingLabel = new Label("Оценка: " + "★".repeat(rating) + "☆".repeat(5 - rating));
        ratingLabel.setStyle("-fx-font-size: 14px;");

        Label commentLabel = new Label("Комментарий: " + (comment != null ? comment : "Нет"));
        commentLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");
        commentLabel.setWrapText(true);

        Label dateLabel = new Label("Дата: " + date);
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #aa9a8a;");

        card.getChildren().addAll(masterLabel, ratingLabel, commentLabel, dateLabel);
        return card;
    }

    public void show() {
        stage.show();
    }
}