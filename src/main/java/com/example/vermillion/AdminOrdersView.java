package com.example.vermillion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminOrdersView {

    private final Stage stage;

    public AdminOrdersView(Stage parentStage) {
        this.stage = new Stage();
        stage.initOwner(parentStage);
        stage.setTitle("Управление заказами - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Управление заказами");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 20;");
        root.setTop(titleLabel);

        TableView<Order> table = new TableView<>();
        TableColumn<Order, Integer> colId = new TableColumn<>("Код");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Order, String> colClient = new TableColumn<>("Клиент");
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        TableColumn<Order, String> colAddress = new TableColumn<>("Адрес");
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        TableColumn<Order, Double> colTotal = new TableColumn<>("Сумма");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        TableColumn<Order, String> colStatus = new TableColumn<>("Статус");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        TableColumn<Order, String> colDate = new TableColumn<>("Дата");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        table.getColumns().addAll(colId, colClient, colAddress, colTotal, colStatus, colDate);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ObservableList<Order> orders = FXCollections.observableArrayList();
        loadOrders(orders);
        table.setItems(orders);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("новый", "оплачен", "в доставке", "доставлен", "отменён");
        Button updateStatusBtn = new Button("Изменить статус");
        updateStatusBtn.setOnAction(e -> {
            Order selected = table.getSelectionModel().getSelectedItem();
            String newStatus = statusCombo.getValue();
            if (selected == null || newStatus == null) {
                showAlert("Ошибка", "Выберите заказ и статус");
                return;
            }
            try (Connection conn = DatabaseHelper.getPublicConnection()) {
                String sql = "UPDATE Заказы SET Статус = ? WHERE Код = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, newStatus);
                stmt.setInt(2, selected.getId());
                stmt.executeUpdate();
                loadOrders(orders);
                table.refresh();
                showAlert("Успех", "Статус обновлён");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox rightPanel = new VBox(10, new Label("Изменить статус"), statusCombo, updateStatusBtn);
        rightPanel.setPadding(new Insets(15));
        rightPanel.setStyle("-fx-background-color: #e8ddd0;");

        root.setCenter(table);
        root.setRight(rightPanel);

        Scene scene = new Scene(root, 1100, 600);
        stage.setScene(scene);
    }

    private void loadOrders(ObservableList<Order> list) {
        list.clear();
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "SELECT Заказы.Код, Клиенты.Имя as clientName, Заказы.АдресДоставки, Заказы.ОбщаяСумма, Заказы.Статус, Заказы.ДатаЗаказа " +
                    "FROM Заказы JOIN Клиенты ON Заказы.КодКлиента = Клиенты.Код ORDER BY Заказы.ДатаЗаказа DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Order(
                        rs.getInt("Код"),
                        rs.getString("clientName"),
                        rs.getString("АдресДоставки"),
                        rs.getDouble("ОбщаяСумма"),
                        rs.getString("Статус"),
                        rs.getString("ДатаЗаказа")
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

    public static class Order {
        private final int id; private final String clientName; private final String address; private final double total; private final String status; private final String date;
        public Order(int id, String clientName, String address, double total, String status, String date) {
            this.id = id; this.clientName = clientName; this.address = address; this.total = total; this.status = status; this.date = date;
        }
        public int getId() { return id; }
        public String getClientName() { return clientName; }
        public String getAddress() { return address; }
        public double getTotal() { return total; }
        public String getStatus() { return status; }
        public String getDate() { return date; }
    }
}