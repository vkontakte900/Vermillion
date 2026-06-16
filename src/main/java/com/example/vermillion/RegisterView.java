package com.example.vermillion;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegisterView {

    private final Stage stage;

    public RegisterView(Stage parentStage) {
        this.stage = new Stage();
        stage.initOwner(parentStage);
        stage.setTitle("Регистрация - Vermillion Touch");

        Label titleLabel = new Label("Регистрация нового клиента");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label lblLogin = new Label("Логин:");
        TextField txtLogin = new TextField();
        txtLogin.setPromptText("Придумайте логин");

        Label lblPassword = new Label("Пароль:");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Придумайте пароль");

        Label lblName = new Label("Ваше имя:");
        TextField txtName = new TextField();
        txtName.setPromptText("Как к вам обращаться");

        Label lblPhone = new Label("Телефон:");
        TextField txtPhone = new TextField();
        txtPhone.setPromptText("+7-XXX-XXX-XX-XX");

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: red;");

        Label lblSuccess = new Label();
        lblSuccess.setStyle("-fx-text-fill: green;");

        Button btnRegister = new Button("Зарегистрироваться");
        Button btnCancel = new Button("Отмена");

        btnRegister.setOnAction(e -> {
            String login = txtLogin.getText().trim();
            String password = txtPassword.getText().trim();
            String name = txtName.getText().trim();
            String phone = txtPhone.getText().trim();

            if (login.isEmpty() || password.isEmpty() || name.isEmpty() || phone.isEmpty()) {
                lblError.setText("Заполните все поля");
                lblSuccess.setText("");
                return;
            }

            boolean success = DatabaseHelper.registerClient(login, password, name, phone);
            if (success) {
                lblSuccess.setText("Регистрация успешна");
                lblError.setText("");
                txtLogin.clear();
                txtPassword.clear();
                txtName.clear();
                txtPhone.clear();

                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                        javafx.application.Platform.runLater(() -> stage.close());
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }).start();
            } else {
                lblError.setText("Логин уже занят");
                lblSuccess.setText("");
            }
        });

        btnCancel.setOnAction(e -> stage.close());

        VBox root = new VBox(15, titleLabel, lblLogin, txtLogin, lblPassword, txtPassword,
                lblName, txtName, lblPhone, txtPhone, btnRegister, btnCancel, lblError, lblSuccess);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f5f0eb;");

        Scene scene = new Scene(root, 400, 550);
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
    }
}