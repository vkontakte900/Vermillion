package com.example.vermillion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminServicesView {

    private final Stage stage;

    public AdminServicesView(Stage parentStage) {
        this.stage = new Stage();
        stage.initOwner(parentStage);
        stage.setTitle("Управление услугами - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Управление услугами");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 20;");
        root.setTop(titleLabel);

        TableView<Service> table = new TableView<>();
        TableColumn<Service, Integer> colId = new TableColumn<>("Код");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Service, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Service, Double> colPrice = new TableColumn<>("Цена");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<Service, Integer> colDuration = new TableColumn<>("Длительность");
        colDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));

        table.getColumns().addAll(colId, colName, colPrice, colDuration);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ObservableList<Service> services = FXCollections.observableArrayList();
        loadServices(services);
        table.setItems(services);

        // Форма добавления
        TextField txtName = new TextField();
        txtName.setPromptText("Название");
        TextField txtPrice = new TextField();
        txtPrice.setPromptText("Цена");
        TextField txtDuration = new TextField();
        txtDuration.setPromptText("Длительность (мин)");

        Label photoLabel = new Label("Фото не выбрано");
        Button btnChoosePhoto = new Button("Выбрать фото");
        final String[] savedPhotoPath = {null};

        btnChoosePhoto.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Выберите фото услуги");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                String timestamp = String.valueOf(System.currentTimeMillis());
                String ext = file.getName().substring(file.getName().lastIndexOf("."));
                String newFileName = "service_" + timestamp + ext;

                File destDir = new File("images/services/");
                if (!destDir.exists()) destDir.mkdirs();

                File destFile = new File(destDir, newFileName);
                try {
                    Files.copy(file.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    savedPhotoPath[0] = "images/services/" + newFileName;
                    photoLabel.setText(file.getName() + " (сохранено)");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    photoLabel.setText("Ошибка копирования");
                }
            }
        });

        Button btnAdd = new Button("Добавить услугу");
        btnAdd.setOnAction(e -> {
            try {
                String name = txtName.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                int duration = Integer.parseInt(txtDuration.getText().trim());
                if (name.isEmpty()) throw new Exception();

                try (Connection conn = DatabaseHelper.getPublicConnection()) {
                    String sql = "INSERT INTO Услуги (Название, Цена, Длительность, ПутьКФото) VALUES (?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, name);
                    stmt.setDouble(2, price);
                    stmt.setInt(3, duration);
                    stmt.setString(4, savedPhotoPath[0]);
                    stmt.executeUpdate();
                    loadServices(services);
                    table.refresh();
                    txtName.clear(); txtPrice.clear(); txtDuration.clear();
                    savedPhotoPath[0] = null;
                    photoLabel.setText("Фото не выбрано");
                    showAlert("Успех", "Услуга добавлена");
                }
            } catch (Exception ex) {
                showAlert("Ошибка", "Проверьте введённые данные");
            }
        });

        Button btnDelete = new Button("Удалить выбранную");
        btnDelete.setOnAction(e -> {
            Service selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try (Connection conn = DatabaseHelper.getPublicConnection()) {
                String sql = "DELETE FROM Услуги WHERE Код = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selected.getId());
                stmt.executeUpdate();
                loadServices(services);
                table.refresh();
                showAlert("Успех", "Услуга удалена");
            } catch (Exception ex) {
                showAlert("Ошибка", "Не удалось удалить");
            }
        });

        VBox formBox = new VBox(10,
                new Label("Добавление услуги"), txtName, txtPrice, txtDuration,
                btnChoosePhoto, photoLabel, btnAdd, new Separator(), btnDelete);
        formBox.setPadding(new Insets(15));
        formBox.setStyle("-fx-background-color: #e8ddd0;");

        root.setCenter(table);
        root.setRight(formBox);

        Scene scene = new Scene(root, 1100, 600);
        stage.setScene(scene);
    }

    private void loadServices(ObservableList<Service> list) {
        list.clear();
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "SELECT Код, Название, Цена, Длительность FROM Услуги";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Service(
                        rs.getInt("Код"),
                        rs.getString("Название"),
                        rs.getDouble("Цена"),
                        rs.getInt("Длительность")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public void show() { stage.show(); }

    public static class Service {
        private final int id; private final String name; private final double price; private final int duration;
        public Service(int id, String name, double price, int duration) {
            this.id = id; this.name = name; this.price = price; this.duration = duration;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getDuration() { return duration; }
    }
}