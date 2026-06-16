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
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminClientsView {

    private final Stage stage;

    public AdminClientsView(Stage parentStage) {
        this.stage = new Stage();
        stage.initOwner(parentStage);
        stage.setTitle("Управление клиентами - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Управление клиентами");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 20;");
        root.setTop(titleLabel);

        TableView<Client> table = new TableView<>();
        TableColumn<Client, Integer> colId = new TableColumn<>("Код");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Client, String> colName = new TableColumn<>("Имя");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Client, String> colPhone = new TableColumn<>("Телефон");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        TableColumn<Client, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Client, String> colNotes = new TableColumn<>("Заметки");
        colNotes.setCellValueFactory(new PropertyValueFactory<>("notes"));

        table.getColumns().addAll(colId, colName, colPhone, colEmail, colNotes);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ObservableList<Client> clients = FXCollections.observableArrayList();
        loadClients(clients);
        table.setItems(clients);

        // Форма добавления клиента
        TextField txtName = new TextField();
        txtName.setPromptText("Имя");
        TextField txtPhone = new TextField();
        txtPhone.setPromptText("Телефон");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("Email");
        TextField txtNotes = new TextField();
        txtNotes.setPromptText("Заметки");
        TextField txtLogin = new TextField();
        txtLogin.setPromptText("Логин");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Пароль");

        Button btnAdd = new Button("Добавить клиента");
        btnAdd.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #5a3e2b; -fx-font-size: 14px; -fx-padding: 8 15;");
        btnAdd.setOnAction(e -> {
            String login = txtLogin.getText().trim();
            String password = txtPassword.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();

            if (login.isEmpty() || password.isEmpty() || name.isEmpty() || phone.isEmpty()) {
                showAlert("Ошибка", "Заполните логин, пароль, имя и телефон");
                return;
            }

            try (Connection conn = DatabaseHelper.getPublicConnection()) {
                conn.setAutoCommit(false);

                String userSql = "INSERT INTO Пользователи (Логин, Пароль, Роль) VALUES (?, ?, 'клиент')";
                PreparedStatement userStmt = conn.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS);
                userStmt.setString(1, login);
                userStmt.setString(2, password);
                userStmt.executeUpdate();

                ResultSet rs = userStmt.getGeneratedKeys();
                int userId = rs.next() ? rs.getInt(1) : -1;

                String clientSql = "INSERT INTO Клиенты (КодПользователя, Имя, Телефон, Email, Заметки) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement clientStmt = conn.prepareStatement(clientSql);
                clientStmt.setInt(1, userId);
                clientStmt.setString(2, name);
                clientStmt.setString(3, phone);
                clientStmt.setString(4, txtEmail.getText().trim());
                clientStmt.setString(5, txtNotes.getText().trim());
                clientStmt.executeUpdate();

                conn.commit();
                loadClients(clients);
                table.refresh();
                txtLogin.clear(); txtPassword.clear(); txtName.clear(); txtPhone.clear(); txtEmail.clear(); txtNotes.clear();
                showAlert("Успех", "Клиент добавлен");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Ошибка", "Не удалось добавить клиента");
            }
        });

        Button btnDelete = new Button("Удалить выбранного");
        btnDelete.setStyle("-fx-background-color: #d4a0a0; -fx-text-fill: #5a3e2b; -fx-font-size: 14px; -fx-padding: 8 15;");
        btnDelete.setOnAction(e -> {
            Client selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Ошибка", "Выберите клиента");
                return;
            }
            try (Connection conn = DatabaseHelper.getPublicConnection()) {
                String sql = "DELETE FROM Клиенты WHERE Код = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selected.getId());
                stmt.executeUpdate();
                loadClients(clients);
                table.refresh();
                showAlert("Успех", "Клиент удалён");
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Ошибка", "Не удалось удалить клиента");
            }
        });

        VBox formBox = new VBox(10,
                new Label("Добавление клиента"), txtLogin, txtPassword, txtName, txtPhone, txtEmail, txtNotes, btnAdd,
                new Separator(), btnDelete);
        formBox.setPadding(new Insets(15));
        formBox.setStyle("-fx-background-color: #e8ddd0;");
        formBox.setAlignment(Pos.TOP_CENTER);

        root.setCenter(table);
        root.setRight(formBox);

        Scene scene = new Scene(root, 1100, 600);
        stage.setScene(scene);
    }

    private void loadClients(ObservableList<Client> list) {
        list.clear();
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "SELECT Код, Имя, Телефон, Email, Заметки FROM Клиенты";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Client(
                        rs.getInt("Код"),
                        rs.getString("Имя"),
                        rs.getString("Телефон"),
                        rs.getString("Email"),
                        rs.getString("Заметки")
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

    public void show() {
        stage.show();
    }

    public static class Client {
        private final int id;
        private final String name;
        private final String phone;
        private final String email;
        private final String notes;

        public Client(int id, String name, String phone, String email, String notes) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.notes = notes;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getNotes() { return notes; }
    }
}