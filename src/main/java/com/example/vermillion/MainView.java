package com.example.vermillion;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainView {

    private final Stage stage;
    private final String role;
    private final String login;

    public MainView(Stage stage, String role, String login) {
        this.stage = stage;
        this.role = role;
        this.login = login;
    }

    public void show() {
        BorderPane root = new BorderPane();

        Label userLabel = new Label("Пользователь: " + login + " | Роль: " + role);
        userLabel.setStyle("-fx-padding: 10; -fx-background-color: #d4c5b0; -fx-font-size: 14px;");
        root.setTop(userLabel);

        VBox menuBox = new VBox(10);
        menuBox.setPadding(new Insets(20));
        menuBox.setAlignment(Pos.TOP_LEFT);
        menuBox.setStyle("-fx-background-color: #f0e8df; -fx-min-width: 200;");

        String buttonStyle = "-fx-font-size: 14px; -fx-min-width: 180; -fx-padding: 10; -fx-background-color: #e8ddd0; -fx-border-radius: 5; -fx-background-radius: 5;";

        // ==================== МАСТЕР ====================
        if ("мастер".equals(role)) {
            Button btnAppointments = new Button("Записи");
            btnAppointments.setStyle(buttonStyle);
            btnAppointments.setOnAction(e -> {
                AppointmentsView appointmentsView = new AppointmentsView(stage, role, login);
                appointmentsView.show();
            });
            Button btnLogout = new Button("Выйти");
            btnLogout.setStyle(buttonStyle + " -fx-background-color: #d4a0a0;");
            btnLogout.setOnAction(e -> {
                stage.close();
                LoginView loginView = new LoginView();
                try {
                    loginView.start(new Stage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            menuBox.getChildren().addAll(btnAppointments, btnLogout);
        }

        // ==================== КЛИЕНТ ====================
        if ("клиент".equals(role)) {
            Button btnMasters = new Button("Мастера");
            Button btnServices = new Button("Услуги");
            Button btnAppointments = new Button("Записи");
            Button btnShop = new Button("Магазин");
            Button btnReviews = new Button("Отзывы");
            Button btnLogout = new Button("Выйти");

            btnMasters.setStyle(buttonStyle);
            btnServices.setStyle(buttonStyle);
            btnAppointments.setStyle(buttonStyle);
            btnShop.setStyle(buttonStyle);
            btnReviews.setStyle(buttonStyle);
            btnLogout.setStyle(buttonStyle + " -fx-background-color: #d4a0a0;");

            btnMasters.setOnAction(e -> {
                MastersView mastersView = new MastersView(stage, login);
                mastersView.show();
            });
            btnServices.setOnAction(e -> {
                ServicesView servicesView = new ServicesView(stage);
                servicesView.show();
            });
            btnAppointments.setOnAction(e -> {
                AppointmentsView appointmentsView = new AppointmentsView(stage, role, login);
                appointmentsView.show();
            });
            btnShop.setOnAction(e -> {
                int clientId = DatabaseHelper.getClientIdByLogin(login);
                if (clientId != -1) {
                    ShopView shopView = new ShopView(stage, clientId);
                    shopView.show();
                } else {
                    showMessage("Ошибка", "Клиент не найден");
                }
            });
            btnReviews.setOnAction(e -> {
                ReviewsView reviewsView = new ReviewsView(stage, login);
                reviewsView.show();
            });
            btnLogout.setOnAction(e -> {
                stage.close();
                LoginView loginView = new LoginView();
                try {
                    loginView.start(new Stage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            menuBox.getChildren().addAll(btnMasters, btnServices, btnAppointments, btnShop, btnReviews, btnLogout);
        }

        // ==================== АДМИН ====================
        if ("админ".equals(role)) {
            Button btnMasters = new Button("Мастера");
            Button btnServices = new Button("Услуги");
            Button btnClients = new Button("Клиенты");
            Button btnAppointments = new Button("Записи");
            Button btnAdminShop = new Button("Управление товарами");
            Button btnLogout = new Button("Выйти");
            Button btnOrders = new Button("Заказы");
            btnOrders.setStyle(buttonStyle);
            btnOrders.setOnAction(e -> {
                AdminOrdersView ordersView = new AdminOrdersView(stage);
                ordersView.show();
            });
            menuBox.getChildren().add(btnOrders);

            btnMasters.setStyle(buttonStyle);
            btnServices.setStyle(buttonStyle);
            btnClients.setStyle(buttonStyle);
            btnAppointments.setStyle(buttonStyle);
            btnAdminShop.setStyle(buttonStyle);
            btnLogout.setStyle(buttonStyle + " -fx-background-color: #d4a0a0;");

            btnMasters.setOnAction(e -> {
                AdminMastersView adminMastersView = new AdminMastersView(stage);
                adminMastersView.show();
            });
            btnServices.setOnAction(e -> {
                AdminServicesView adminServicesView = new AdminServicesView(stage);
                adminServicesView.show();
            });
            btnClients.setOnAction(e -> {
                AdminClientsView adminClientsView = new AdminClientsView(stage);
                adminClientsView.show();
            });
            btnAppointments.setOnAction(e -> {
                AppointmentsView appointmentsView = new AppointmentsView(stage, role, login);
                appointmentsView.show();
            });
            btnAdminShop.setOnAction(e -> {
                AdminShopView adminShopView = new AdminShopView(stage);
                adminShopView.show();
            });
            btnLogout.setOnAction(e -> {
                stage.close();
                LoginView loginView = new LoginView();
                try {
                    loginView.start(new Stage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            menuBox.getChildren().addAll(btnMasters, btnServices, btnClients, btnAppointments, btnAdminShop, btnLogout);
        }

        root.setLeft(menuBox);

        Label welcome = new Label("Добро пожаловать, " + login + "!");
        welcome.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 40;");
        root.setCenter(welcome);

        Scene scene = new Scene(root, 1000, 600);
        stage.setTitle("Vermillion Touch - Главное меню");
        stage.setScene(scene);
        stage.show();
    }

    private void showMessage(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}