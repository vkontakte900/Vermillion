package com.example.vermillion;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        Label titleLabel = new Label("Vermillion Touch");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label lblLogin = new Label("Логин:");
        TextField txtLogin = new TextField();
        txtLogin.setPromptText("Введите логин");

        Label lblPassword = new Label("Пароль:");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Введите пароль");

        Button btnLogin = new Button("Войти");
        Button btnRegister = new Button("Регистрация");
        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: red;");


        btnLogin.setOnAction(e -> {
            String login = txtLogin.getText().trim();
            String password = txtPassword.getText().trim();

            if (login.isEmpty() || password.isEmpty()) {
                lblError.setText("Заполните логин и пароль");
                return;
            }

            String role = DatabaseHelper.checkLogin(login, password);
            if (role == null) {
                lblError.setText("Неверный логин или пароль");
            } else {
                lblError.setText("");
                openMainView(role, login);
            }
        });

        btnRegister.setOnAction(e -> {
            RegisterView registerView = new RegisterView(primaryStage);
            registerView.show();
        });

        VBox root = new VBox(15, titleLabel, lblLogin, txtLogin, lblPassword, txtPassword, btnLogin,btnRegister, lblError);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f5f0eb;");

        Scene scene = new Scene(root, 400, 450);
        primaryStage.setTitle("Авторизация - Vermillion Touch");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void openMainView(String role, String login) {
        MainView mainView = new MainView(primaryStage, role, login);
        mainView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
