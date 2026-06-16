package com.example.vermillion;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AppointmentBookingView {

    private final Stage stage;
    private final String login;
    private final int masterId;
    private final String masterName;
    private String selectedTime = null;
    private Button lastSelectedButton = null;

    public AppointmentBookingView(Stage parentStage, String login, int masterId, String masterName) {
        this.stage = new Stage();
        this.login = login;
        this.masterId = masterId;
        this.masterName = masterName;
        stage.initOwner(parentStage);
        stage.setTitle("Запись к мастеру - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(20));
        mainBox.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("Запись к мастеру");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #5a3e2b;");
        Label masterLabel = new Label(masterName);
        masterLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #8b6b4a;");

        VBox masterCard = new VBox(5);
        masterCard.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        masterCard.setPadding(new Insets(15));
        masterCard.setMaxWidth(400);
        masterCard.setAlignment(Pos.CENTER);
        masterCard.getChildren().addAll(titleLabel, masterLabel);

        Label serviceLabel = new Label("Выберите услугу:");
        serviceLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #5a3e2b;");
        ComboBox<Service> serviceCombo = new ComboBox<>();
        serviceCombo.setPromptText("Услуга");
        serviceCombo.setPrefWidth(300);
        loadServices(serviceCombo);

        Label dateLabel = new Label("Выберите дату:");
        dateLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #5a3e2b;");
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("ДД.ММ.ГГГГ");
        datePicker.setValue(LocalDate.now().plusDays(1));
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        Label timeLabel = new Label("Выберите время:");
        timeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #5a3e2b;");
        GridPane timeGrid = new GridPane();
        timeGrid.setHgap(10);
        timeGrid.setVgap(10);
        timeGrid.setAlignment(Pos.CENTER);

        // Поле для заметки (необязательное)
        Label noteLabel = new Label("Заметка для мастера (необязательно):");
        noteLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #5a3e2b;");
        TextArea noteArea = new TextArea();
        noteArea.setPromptText("Напишите пожелания или вопросы мастеру...");
        noteArea.setPrefRowCount(3);
        noteArea.setPrefWidth(350);
        noteArea.setWrapText(true);

        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-font-size: 14px;");

        Button confirmButton = new Button("Подтвердить запись");
        confirmButton.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #5a3e2b; -fx-font-size: 14px; -fx-padding: 8 20; -fx-background-radius: 8;");
        confirmButton.setDisable(true);

        Runnable updateTimeGrid = () -> {
            timeGrid.getChildren().clear();
            selectedTime = null;
            lastSelectedButton = null;
            confirmButton.setDisable(true);

            LocalDate selectedDate = datePicker.getValue();
            Service selectedService = serviceCombo.getSelectionModel().getSelectedItem();
            if (selectedDate == null || selectedService == null) return;

            List<String> bookedTimes = getBookedTimes(masterId, selectedDate);

            int row = 0;
            int col = 0;
            for (int hour = 9; hour <= 19; hour++) {
                String time = String.format("%02d:00", hour);
                Button timeButton = new Button(time);
                timeButton.setPrefWidth(80);

                if (bookedTimes.contains(time)) {
                    timeButton.setDisable(true);
                    timeButton.setStyle("-fx-background-color: #e8ddd0; -fx-text-fill: #aa9a8a;");
                } else {
                    timeButton.setStyle("-fx-background-color: #f0e8df; -fx-text-fill: #5a3e2b; -fx-cursor: hand;");
                    timeButton.setOnAction(ev -> {
                        if (lastSelectedButton != null) {
                            lastSelectedButton.setStyle("-fx-background-color: #f0e8df; -fx-text-fill: #5a3e2b; -fx-cursor: hand;");
                        }
                        selectedTime = time;
                        lastSelectedButton = timeButton;
                        timeButton.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #3a2a1a; -fx-font-weight: bold;");
                        confirmButton.setDisable(false);
                    });
                }
                timeGrid.add(timeButton, col, row);
                col++;
                if (col > 2) {
                    col = 0;
                    row++;
                }
            }
        };

        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> updateTimeGrid.run());
        serviceCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateTimeGrid.run());

        confirmButton.setOnAction(e -> {
            Service selectedService = serviceCombo.getSelectionModel().getSelectedItem();
            LocalDate selectedDate = datePicker.getValue();
            if (selectedService == null || selectedDate == null || selectedTime == null) {
                resultLabel.setText("Заполните все поля");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }
            String note = noteArea.getText().trim();
            bookAppointment(selectedService.getId(), selectedDate, selectedTime, note, resultLabel, confirmButton, timeGrid);
        });

        mainBox.getChildren().addAll(masterCard, serviceLabel, serviceCombo, dateLabel, datePicker, timeLabel, timeGrid, noteLabel, noteArea, confirmButton, resultLabel);

        ScrollPane scrollPane = new ScrollPane(mainBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f9f6f2; -fx-background-color: #f9f6f2;");
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 500, 750);
        stage.setScene(scene);
    }

    private List<String> getBookedTimes(int masterId, LocalDate date) {
        List<String> booked = new ArrayList<>();
        String sql = "SELECT ДатаВремя FROM Записи WHERE КодМастера = ? AND CAST(ДатаВремя AS DATE) = ? AND Статус IN ('ожидает', 'подтверждена')";
        try (Connection conn = DatabaseHelper.getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, masterId);
            stmt.setString(2, date.toString());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String fullDateTime = rs.getString("ДатаВремя");
                if (fullDateTime != null && fullDateTime.length() >= 16) {
                    booked.add(fullDateTime.substring(11, 16));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return booked;
    }

    private void loadServices(ComboBox<Service> combo) {
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "SELECT Код, Название, Цена FROM Услуги";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                combo.getItems().add(new Service(rs.getInt("Код"), rs.getString("Название"), rs.getDouble("Цена")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void bookAppointment(int serviceId, LocalDate date, String time, String note, Label resultLabel, Button confirmButton, GridPane timeGrid) {
        String dateTimeStr = date.toString() + "T" + time + ":00";

        int clientId = DatabaseHelper.getClientIdByLogin(login);
        if (clientId == -1) {
            resultLabel.setText("Клиент не найден. Зарегистрируйтесь.");
            resultLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String checkSql = "SELECT COUNT(*) FROM Записи WHERE КодМастера = ? AND ДатаВремя = ? AND Статус IN ('ожидает', 'подтверждена')";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, masterId);
            checkStmt.setString(2, dateTimeStr);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                resultLabel.setText("Это время уже занято. Выберите другое.");
                resultLabel.setStyle("-fx-text-fill: red;");
                updateTimeGrid(timeGrid, date);
                return;
            }

            String sql = "INSERT INTO Записи (КодКлиента, КодМастера, КодУслуги, ДатаВремя, Статус, ЗаметкиМастера) VALUES (?, ?, ?, ?, 'ожидает', ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, clientId);
            stmt.setInt(2, masterId);
            stmt.setInt(3, serviceId);
            stmt.setString(4, dateTimeStr);
            stmt.setString(5, note.isEmpty() ? null : note);
            stmt.executeUpdate();

            resultLabel.setText("Запись успешно создана!");
            resultLabel.setStyle("-fx-text-fill: green;");
            confirmButton.setDisable(true);

            for (javafx.scene.Node node : timeGrid.getChildren()) {
                if (node instanceof Button) {
                    Button btn = (Button) node;
                    if (btn.getText().equals(time)) {
                        btn.setDisable(true);
                        btn.setStyle("-fx-background-color: #e8ddd0; -fx-text-fill: #aa9a8a;");
                        break;
                    }
                }
            }
            selectedTime = null;
            lastSelectedButton = null;
        } catch (Exception ex) {
            resultLabel.setText("Ошибка: " + ex.getMessage());
            resultLabel.setStyle("-fx-text-fill: red;");
            ex.printStackTrace();
        }
    }

    private void updateTimeGrid(GridPane timeGrid, LocalDate date) {
        List<String> bookedTimes = getBookedTimes(masterId, date);
        for (javafx.scene.Node node : timeGrid.getChildren()) {
            if (node instanceof Button) {
                Button btn = (Button) node;
                if (bookedTimes.contains(btn.getText())) {
                    btn.setDisable(true);
                    btn.setStyle("-fx-background-color: #e8ddd0; -fx-text-fill: #aa9a8a;");
                }
            }
        }
    }

    public void show() {
        stage.show();
    }

    private static class Service {
        private final int id;
        private final String name;
        private final double price;

        public Service(int id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        @Override
        public String toString() { return name + " (" + price + " руб.)"; }
    }
}