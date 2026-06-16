package com.example.vermillion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AppointmentsView {

    private final Stage stage;
    private final String role;
    private final String login;

    public AppointmentsView(Stage parentStage, String role, String login) {
        this.stage = new Stage();
        this.role = role;
        this.login = login;
        stage.initOwner(parentStage);
        stage.setTitle("Записи - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Мои записи");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 20; -fx-text-fill: #5a3e2b;");
        root.setTop(titleLabel);

        VBox cardsContainer = new VBox(15);
        cardsContainer.setPadding(new Insets(20));
        cardsContainer.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f9f6f2; -fx-background-color: #f9f6f2;");
        root.setCenter(scrollPane);

        Button refreshButton = new Button("Обновить");
        refreshButton.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #5a3e2b; -fx-font-size: 14px; -fx-padding: 8 20; -fx-background-radius: 8;");
        refreshButton.setOnAction(e -> {
            cardsContainer.getChildren().clear();
            loadAppointments(cardsContainer);
        });

        VBox bottomBox = new VBox(10, refreshButton);
        bottomBox.setPadding(new Insets(10));
        bottomBox.setAlignment(Pos.CENTER);
        root.setBottom(bottomBox);

        loadAppointments(cardsContainer);

        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
    }

    private void loadAppointments(VBox container) {
        if ("клиент".equals(role)) {
            loadClientAppointments(container);
        } else if ("мастер".equals(role)) {
            loadMasterAppointments(container);
        } else {
            loadAdminAppointments(container);
        }
    }

    // ==================== КЛИЕНТ ====================
    private void loadClientAppointments(VBox container) {
        int clientId = DatabaseHelper.getClientIdByLogin(login);
        if (clientId == -1) {
            showEmptyMessage(container, "Клиент не найден");
            return;
        }

        String sql = "SELECT a.Код, a.ДатаВремя, a.Статус, a.ЗаметкиМастера, " +
                "m.Имя as masterName, s.Название as serviceName " +
                "FROM Записи a " +
                "JOIN Мастера m ON a.КодМастера = m.Код " +
                "JOIN Услуги s ON a.КодУслуги = s.Код " +
                "WHERE a.КодКлиента = ? ORDER BY a.ДатаВремя DESC";

        try (Connection conn = DatabaseHelper.getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                int appointmentId = rs.getInt("Код");
                String masterName = rs.getString("masterName");
                String serviceName = rs.getString("serviceName");
                String dateTime = rs.getString("ДатаВремя");
                String status = rs.getString("Статус");
                String note = rs.getString("ЗаметкиМастера");

                VBox card = createClientCard(appointmentId, masterName, serviceName, dateTime, status, note);
                container.getChildren().add(card);
            }
            if (!hasRecords) showEmptyMessage(container, "У вас пока нет записей");
        } catch (Exception e) {
            e.printStackTrace();
            showEmptyMessage(container, "Ошибка загрузки");
        }
    }

    private VBox createClientCard(int appointmentId, String masterName, String serviceName, String dateTime, String status, String note) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));
        card.setMaxWidth(600);
        card.setPrefWidth(600);

        Label masterLabel = new Label("Мастер: " + masterName);
        masterLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #3a2a1a;");

        Label serviceLabel = new Label("Услуга: " + serviceName);
        serviceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label dateLabel = new Label("Дата и время: " + dateTime);
        dateLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label statusLabel = new Label("Статус: " + status);
        statusLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8b6b4a;");

        Label noteLabel = new Label("Заметка мастера: " + (note != null ? note : "Нет"));
        noteLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #8b6b4a;");

        card.getChildren().addAll(masterLabel, serviceLabel, dateLabel, statusLabel, noteLabel);

        // Кнопка оставить отзыв только для выполненных записей, если ещё не оставлен
        if ("выполнена".equals(status)) {
            boolean alreadyReviewed = DatabaseHelper.hasReview(appointmentId);
            if (!alreadyReviewed) {
                Button reviewButton = new Button("Оставить отзыв");
                reviewButton.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #5a3e2b; -fx-font-size: 12px; -fx-padding: 5 12; -fx-background-radius: 8;");
                reviewButton.setOnAction(e -> openReviewDialog(appointmentId, card, reviewButton));
                card.getChildren().add(reviewButton);
            } else {
                Label reviewedLabel = new Label("Отзыв оставлен");
                reviewedLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8b6b4a;");
                card.getChildren().add(reviewedLabel);
            }
        }

        return card;
    }

    private void openReviewDialog(int appointmentId, VBox card, Button reviewButton) {
        Stage dialog = new Stage();
        dialog.initOwner(stage);
        dialog.setTitle("Оставить отзыв");

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER);

        Label lblRating = new Label("Оценка (1-5):");
        ComboBox<Integer> ratingCombo = new ComboBox<>();
        ratingCombo.getItems().addAll(1, 2, 3, 4, 5);
        ratingCombo.setValue(5);

        Label lblComment = new Label("Комментарий:");
        TextArea txtComment = new TextArea();
        txtComment.setPromptText("Расскажите о впечатлениях...");
        txtComment.setPrefRowCount(3);

        Button btnSubmit = new Button("Отправить отзыв");
        btnSubmit.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #5a3e2b; -fx-font-size: 14px; -fx-padding: 8 15;");
        btnSubmit.setOnAction(e -> {
            int rating = ratingCombo.getValue();
            String comment = txtComment.getText().trim();

            String getIdsSql = "SELECT КодКлиента, КодМастера FROM Записи WHERE Код = ?";
            try (Connection conn = DatabaseHelper.getPublicConnection();
                 PreparedStatement stmt = conn.prepareStatement(getIdsSql)) {
                stmt.setInt(1, appointmentId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    int clientId = rs.getInt("КодКлиента");
                    int masterId = rs.getInt("КодМастера");

                    String insertSql = "INSERT INTO Отзывы (КодКлиента, КодМастера, Оценка, Комментарий, КодЗаписи) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                    insertStmt.setInt(1, clientId);
                    insertStmt.setInt(2, masterId);
                    insertStmt.setInt(3, rating);
                    insertStmt.setString(4, comment);
                    insertStmt.setInt(5, appointmentId);
                    insertStmt.executeUpdate();

                    // Закрываем диалог
                    dialog.close();

                    // Обновляем карточку: убираем кнопку, добавляем надпись
                    javafx.application.Platform.runLater(() -> {
                        card.getChildren().remove(reviewButton);
                        Label reviewedLabel = new Label("Отзыв оставлен");
                        reviewedLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8b6b4a;");
                        card.getChildren().add(reviewedLabel);
                    });

                    showAlert("Спасибо", "Ваш отзыв сохранён");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Ошибка", "Не удалось сохранить отзыв");
            }
        });

        box.getChildren().addAll(lblRating, ratingCombo, lblComment, txtComment, btnSubmit);
        Scene scene = new Scene(box, 400, 350);
        dialog.setScene(scene);
        dialog.show();
    }

    // ==================== МАСТЕР ====================
    private void loadMasterAppointments(VBox container) {
        int masterId = DatabaseHelper.getMasterIdByLogin(login);
        if (masterId == -1) {
            showEmptyMessage(container, "Мастер не найден");
            return;
        }

        String sql = "SELECT a.Код, a.ДатаВремя, a.Статус, a.ЗаметкиМастера, " +
                "c.Имя as clientName, s.Название as serviceName " +
                "FROM Записи a " +
                "JOIN Клиенты c ON a.КодКлиента = c.Код " +
                "JOIN Услуги s ON a.КодУслуги = s.Код " +
                "WHERE a.КодМастера = ?";

        try (Connection conn = DatabaseHelper.getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, masterId);
            ResultSet rs = stmt.executeQuery();
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                int id = rs.getInt("Код");
                String clientName = rs.getString("clientName");
                String dateTime = rs.getString("ДатаВремя");
                String status = rs.getString("Статус");
                String note = rs.getString("ЗаметкиМастера");
                String serviceName = rs.getString("serviceName");

                VBox card = createMasterCard(id, clientName, serviceName, dateTime, status, note);
                container.getChildren().add(card);
            }
            if (!hasRecords) showEmptyMessage(container, "Нет записей");
        } catch (Exception e) {
            e.printStackTrace();
            showEmptyMessage(container, "Ошибка загрузки");
        }
    }

    private VBox createMasterCard(int id, String clientName, String serviceName, String dateTime, String status, String note) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));
        card.setMaxWidth(600);
        card.setPrefWidth(600);

        Label clientLabel = new Label("Клиент: " + clientName);
        clientLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #3a2a1a;");

        Label serviceLabel = new Label("Услуга: " + serviceName);
        serviceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label dateLabel = new Label("Дата и время: " + dateTime);
        dateLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label statusLabel = new Label("Статус: " + status);
        statusLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8b6b4a;");

        Label noteLabel = new Label("Заметка клиента: " + (note != null ? note : "Нет"));
        noteLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #8b6b4a;");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        if (!"отменена".equals(status) && !"выполнена".equals(status)) {
            Button confirmBtn = new Button("Подтвердить");
            Button cancelBtn = new Button("Отменить");
            Button completeBtn = new Button("Выполнено");

            String btnStyle = "-fx-background-color: #e8ddd0; -fx-text-fill: #5a3e2b; -fx-font-size: 12px; -fx-padding: 5 12; -fx-background-radius: 8;";
            confirmBtn.setStyle(btnStyle);
            cancelBtn.setStyle(btnStyle);
            completeBtn.setStyle(btnStyle);

            confirmBtn.setOnAction(e -> updateStatus(id, "подтверждена", statusLabel, card));
            cancelBtn.setOnAction(e -> updateStatus(id, "отменена", statusLabel, card));
            completeBtn.setOnAction(e -> updateStatus(id, "выполнена", statusLabel, card));

            buttonBox.getChildren().addAll(confirmBtn, cancelBtn, completeBtn);
        }

        card.getChildren().addAll(clientLabel, serviceLabel, dateLabel, statusLabel, noteLabel, buttonBox);
        return card;
    }

    private void updateStatus(int appointmentId, String newStatus, Label statusLabel, VBox card) {
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "UPDATE Записи SET Статус = ? WHERE Код = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newStatus);
            stmt.setInt(2, appointmentId);
            stmt.executeUpdate();

            statusLabel.setText("Статус: " + newStatus);

            for (javafx.scene.Node node : card.getChildren()) {
                if (node instanceof HBox) {
                    node.setDisable(true);
                    node.setVisible(false);
                }
            }

            showAlert("Статус изменён", "Запись " + newStatus);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось изменить статус");
        }
    }

    // ==================== АДМИН ====================
    private void loadAdminAppointments(VBox container) {
        String sql = "SELECT a.Код, a.ДатаВремя, a.Статус, a.ЗаметкиМастера, " +
                "c.Имя as clientName, m.Имя as masterName, s.Название as serviceName " +
                "FROM Записи a " +
                "JOIN Клиенты c ON a.КодКлиента = c.Код " +
                "JOIN Мастера m ON a.КодМастера = m.Код " +
                "JOIN Услуги s ON a.КодУслуги = s.Код " +
                "ORDER BY a.ДатаВремя DESC";

        try (Connection conn = DatabaseHelper.getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                VBox card = createAdminCard(
                        rs.getString("clientName"),
                        rs.getString("masterName"),
                        rs.getString("serviceName"),
                        rs.getString("ДатаВремя"),
                        rs.getString("Статус"),
                        rs.getString("ЗаметкиМастера")
                );
                container.getChildren().add(card);
            }
            if (!hasRecords) showEmptyMessage(container, "Нет записей");
        } catch (Exception e) {
            e.printStackTrace();
            showEmptyMessage(container, "Ошибка загрузки");
        }
    }

    private VBox createAdminCard(String clientName, String masterName, String serviceName, String dateTime, String status, String note) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));
        card.setMaxWidth(600);
        card.setPrefWidth(600);
        card.getChildren().addAll(
                new Label("Клиент: " + clientName),
                new Label("Мастер: " + masterName),
                new Label("Услуга: " + serviceName),
                new Label("Дата и время: " + dateTime),
                new Label("Статус: " + status),
                new Label("Заметка: " + (note != null ? note : "Нет"))
        );
        for (javafx.scene.Node node : card.getChildren()) {
            if (node instanceof Label) {
                ((Label) node).setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");
            }
        }
        return card;
    }

    private void showEmptyMessage(VBox container, String message) {
        Label emptyLabel = new Label(message);
        emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #aa9a8a; -fx-padding: 40;");
        container.getChildren().add(emptyLabel);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void show() {
        stage.show();
    }
}