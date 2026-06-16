package com.example.vermillion;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ServicesView {

    private final Stage stage;

    public ServicesView(Stage parentStage) {
        this.stage = new Stage();
        stage.initOwner(parentStage);
        stage.setTitle("Услуги - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Наши услуги");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 20; -fx-text-fill: #5a3e2b;");
        root.setTop(titleLabel);

        VBox cardsContainer = new VBox(15);
        cardsContainer.setPadding(new Insets(20));
        cardsContainer.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f9f6f2; -fx-background-color: #f9f6f2;");
        root.setCenter(scrollPane);

        loadServices(cardsContainer);

        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
    }

    private void loadServices(VBox container) {
        String sql = "SELECT Название, Цена, Длительность, ПутьКФото FROM Услуги";

        try (Connection conn = DatabaseHelper.getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            boolean hasServices = false;
            while (rs.next()) {
                hasServices = true;
                String name = rs.getString("Название");
                double price = rs.getDouble("Цена");
                int duration = rs.getInt("Длительность");
                String photoPath = rs.getString("ПутьКФото");

                VBox card = createServiceCard(name, price, duration, photoPath);
                container.getChildren().add(card);
            }

            if (!hasServices) {
                Label emptyLabel = new Label("Услуги временно не добавлены");
                emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #aa9a8a; -fx-padding: 40;");
                container.getChildren().add(emptyLabel);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Label errorLabel = new Label("Ошибка загрузки услуг");
            errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: red; -fx-padding: 40;");
            container.getChildren().add(errorLabel);
        }
    }

    private VBox createServiceCard(String name, double price, int duration, String photoPath) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));
        card.setMaxWidth(600);
        card.setPrefWidth(600);

        HBox topBox = new HBox(15);
        topBox.setAlignment(Pos.CENTER_LEFT);

        ImageView imageView = new ImageView();
        if (photoPath != null && !photoPath.isEmpty()) {
            try {
                File file = new File(photoPath);
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString(), 80, 80, true, true);
                    imageView.setImage(image);
                }
            } catch (Exception e) {
                imageView = null;
            }
        }
        if (imageView == null) {
            imageView = new ImageView();
            imageView.setFitWidth(80);
            imageView.setFitHeight(80);
        }

        VBox infoBox = new VBox(5);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #3a2a1a;");

        Label priceLabel = new Label("Цена: " + price + " руб.");
        priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label durationLabel = new Label("Длительность: " + duration + " мин.");
        durationLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        infoBox.getChildren().addAll(nameLabel, priceLabel, durationLabel);
        topBox.getChildren().addAll(imageView, infoBox);
        card.getChildren().add(topBox);

        return card;
    }

    public void show() {
        stage.show();
    }
}