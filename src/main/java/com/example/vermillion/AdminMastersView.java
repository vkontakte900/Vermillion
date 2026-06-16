package com.example.vermillion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminMastersView {

    private final Stage stage;

    public AdminMastersView(Stage parentStage) {
        this.stage = new Stage();
        stage.initOwner(parentStage);
        stage.setTitle("Управление мастерами - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Управление мастерами");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 20;");
        root.setTop(titleLabel);

        TableView<Master> table = new TableView<>();
        TableColumn<Master, Integer> colId = new TableColumn<>("Код");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Master, String> colName = new TableColumn<>("Имя");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Master, String> colPhone = new TableColumn<>("Телефон");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        TableColumn<Master, String> colSpec = new TableColumn<>("Специализация");
        colSpec.setCellValueFactory(new PropertyValueFactory<>("specialty"));
        TableColumn<Master, Double> colRating = new TableColumn<>("Рейтинг");
        colRating.setCellValueFactory(new PropertyValueFactory<>("rating"));

        table.getColumns().addAll(colId, colName, colPhone, colSpec, colRating);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ObservableList<Master> masters = FXCollections.observableArrayList();
        loadMasters(masters);
        table.setItems(masters);

        // Форма добавления
        TextField txtName = new TextField();
        txtName.setPromptText("Имя");
        TextField txtPhone = new TextField();
        txtPhone.setPromptText("Телефон");
        TextField txtSpec = new TextField();
        txtSpec.setPromptText("Специализация");
        TextField txtLogin = new TextField();
        txtLogin.setPromptText("Логин");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Пароль");

        Label photoLabel = new Label("Фото не выбрано");
        Button btnChoosePhoto = new Button("Выбрать фото");
        final String[] savedPhotoPath = {null};

        btnChoosePhoto.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Выберите фото мастера");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                // Создаём уникальное имя файла
                String timestamp = String.valueOf(System.currentTimeMillis());
                String ext = file.getName().substring(file.getName().lastIndexOf("."));
                String newFileName = "master_" + timestamp + ext;

                // Папка назначения внутри проекта
                File destDir = new File("images/masters/");
                if (!destDir.exists()) destDir.mkdirs();

                File destFile = new File(destDir, newFileName);
                try {
                    Files.copy(file.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    savedPhotoPath[0] = "images/masters/" + newFileName;
                    photoLabel.setText(file.getName() + " (сохранено)");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    photoLabel.setText("Ошибка копирования");
                }
            }
        });

        Button btnAdd = new Button("Добавить мастера");
        btnAdd.setOnAction(e -> {
            String login = txtLogin.getText().trim();
            String password = txtPassword.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();
            String spec = txtSpec.getText().trim();

            if (login.isEmpty() || password.isEmpty() || name.isEmpty() || phone.isEmpty()) {
                showAlert("Ошибка", "Заполните логин, пароль, имя и телефон");
                return;
            }

            try (Connection conn = DatabaseHelper.getPublicConnection()) {
                conn.setAutoCommit(false);
                String userSql = "INSERT INTO Пользователи (Логин, Пароль, Роль) VALUES (?, ?, 'мастер')";
                PreparedStatement userStmt = conn.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS);
                userStmt.setString(1, login);
                userStmt.setString(2, password);
                userStmt.executeUpdate();
                ResultSet rs = userStmt.getGeneratedKeys();
                int userId = rs.next() ? rs.getInt(1) : -1;

                String masterSql = "INSERT INTO Мастера (КодПользователя, Имя, Телефон, Специализация, Рейтинг, ПутьКФото) VALUES (?, ?, ?, ?, 5.0, ?)";
                PreparedStatement masterStmt = conn.prepareStatement(masterSql);
                masterStmt.setInt(1, userId);
                masterStmt.setString(2, name);
                masterStmt.setString(3, phone);
                masterStmt.setString(4, spec);
                masterStmt.setString(5, savedPhotoPath[0]);
                masterStmt.executeUpdate();

                conn.commit();
                loadMasters(masters);
                table.refresh();
                txtName.clear(); txtPhone.clear(); txtSpec.clear(); txtLogin.clear(); txtPassword.clear();
                savedPhotoPath[0] = null;
                photoLabel.setText("Фото не выбрано");
                showAlert("Успех", "Мастер добавлен");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Ошибка", "Не удалось добавить мастера");
            }
        });

        Button btnDelete = new Button("Удалить выбранного");
        btnDelete.setOnAction(e -> {
            Master selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Ошибка", "Выберите мастера");
                return;
            }
            try (Connection conn = DatabaseHelper.getPublicConnection()) {
                String sql = "DELETE FROM Мастера WHERE Код = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selected.getId());
                stmt.executeUpdate();
                loadMasters(masters);
                table.refresh();
                showAlert("Успех", "Мастер удалён");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Ошибка", "Не удалось удалить мастера");
            }
        });

        VBox formBox = new VBox(10,
                new Label("Добавление мастера"), txtLogin, txtPassword, txtName, txtPhone, txtSpec,
                btnChoosePhoto, photoLabel, btnAdd, new Separator(), btnDelete);
        formBox.setPadding(new Insets(15));
        formBox.setStyle("-fx-background-color: #e8ddd0;");

        root.setCenter(table);
        root.setRight(formBox);

        Scene scene = new Scene(root, 1100, 600);
        stage.setScene(scene);
    }

    private void loadMasters(ObservableList<Master> list) {
        list.clear();
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "SELECT Код, Имя, Телефон, Специализация, Рейтинг, ПутьКФото FROM Мастера";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Master(
                        rs.getInt("Код"),
                        rs.getString("Имя"),
                        rs.getString("Телефон"),
                        rs.getString("Специализация"),
                        rs.getDouble("Рейтинг")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public void show() { stage.show(); }

    public static class Master {
        private final int id; private final String name; private final String phone; private final String specialty; private final double rating;
        public Master(int id, String name, String phone, String specialty, double rating) {
            this.id = id; this.name = name; this.phone = phone; this.specialty = specialty; this.rating = rating;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getSpecialty() { return specialty; }
        public double getRating() { return rating; }
    }
}