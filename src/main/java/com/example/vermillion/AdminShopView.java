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

public class AdminShopView {

    private final Stage stage;

    public AdminShopView(Stage parentStage) {
        this.stage = new Stage();
        stage.initOwner(parentStage);
        stage.setTitle("Управление товарами - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Управление товарами");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 20;");
        root.setTop(titleLabel);

        TableView<Product> table = new TableView<>();
        TableColumn<Product, Integer> colId = new TableColumn<>("Код");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Product, String> colName = new TableColumn<>("Название");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Product, Double> colPrice = new TableColumn<>("Цена");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<Product, Integer> colStock = new TableColumn<>("Остаток");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        table.getColumns().addAll(colId, colName, colPrice, colStock);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        ObservableList<Product> products = FXCollections.observableArrayList();
        loadProducts(products);
        table.setItems(products);

        // Форма добавления
        TextField txtName = new TextField();
        txtName.setPromptText("Название");
        TextField txtPrice = new TextField();
        txtPrice.setPromptText("Цена");
        TextField txtStock = new TextField();
        txtStock.setPromptText("Количество");
        TextField txtCategory = new TextField();
        txtCategory.setPromptText("Категория");
        TextArea txtDescription = new TextArea();
        txtDescription.setPromptText("Описание");
        txtDescription.setPrefRowCount(3);

        Label photoLabel = new Label("Фото не выбрано");
        Button btnChoosePhoto = new Button("Выбрать фото");
        final String[] savedPhotoPath = {null};

        btnChoosePhoto.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Выберите фото товара");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Изображения", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                String timestamp = String.valueOf(System.currentTimeMillis());
                String ext = file.getName().substring(file.getName().lastIndexOf("."));
                String newFileName = "product_" + timestamp + ext;

                File destDir = new File("images/products/");
                if (!destDir.exists()) destDir.mkdirs();

                File destFile = new File(destDir, newFileName);
                try {
                    Files.copy(file.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    savedPhotoPath[0] = "images/products/" + newFileName;
                    photoLabel.setText(file.getName() + " (сохранено)");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    photoLabel.setText("Ошибка копирования");
                }
            }
        });

        Button btnAdd = new Button("Добавить товар");
        btnAdd.setOnAction(e -> {
            try {
                String name = txtName.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                int stock = Integer.parseInt(txtStock.getText().trim());
                String category = txtCategory.getText().trim();
                String description = txtDescription.getText().trim();

                if (name.isEmpty()) throw new Exception();

                try (Connection conn = DatabaseHelper.getPublicConnection()) {
                    String sql = "INSERT INTO Товары (Название, Описание, Цена, КоличествоНаСкладе, Категория, ПутьКФото) VALUES (?, ?, ?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, name);
                    stmt.setString(2, description);
                    stmt.setDouble(3, price);
                    stmt.setInt(4, stock);
                    stmt.setString(5, category);
                    stmt.setString(6, savedPhotoPath[0]);
                    stmt.executeUpdate();
                    loadProducts(products);
                    table.refresh();
                    txtName.clear(); txtPrice.clear(); txtStock.clear(); txtCategory.clear(); txtDescription.clear();
                    savedPhotoPath[0] = null;
                    photoLabel.setText("Фото не выбрано");
                    showAlert("Успех", "Товар добавлен");
                }
            } catch (Exception ex) {
                showAlert("Ошибка", "Проверьте введённые данные");
            }
        });

        Button btnRestock = new Button("Пополнить остатки");
        TextField txtRestockId = new TextField();
        txtRestockId.setPromptText("Код товара");
        TextField txtRestockQty = new TextField();
        txtRestockQty.setPromptText("Количество");
        btnRestock.setOnAction(e -> {
            try {
                int id = Integer.parseInt(txtRestockId.getText().trim());
                int qty = Integer.parseInt(txtRestockQty.getText().trim());
                try (Connection conn = DatabaseHelper.getPublicConnection()) {
                    String sql = "UPDATE Товары SET КоличествоНаСкладе = КоличествоНаСкладе + ? WHERE Код = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setInt(1, qty);
                    stmt.setInt(2, id);
                    stmt.executeUpdate();
                    loadProducts(products);
                    table.refresh();
                    txtRestockId.clear(); txtRestockQty.clear();
                    showAlert("Успех", "Остатки пополнены");
                }
            } catch (Exception ex) {
                showAlert("Ошибка", "Проверьте код и количество");
            }
        });

        Button btnDelete = new Button("Удалить выбранный товар");
        btnDelete.setOnAction(e -> {
            Product selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            try (Connection conn = DatabaseHelper.getPublicConnection()) {
                String sql = "DELETE FROM Товары WHERE Код = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selected.getId());
                stmt.executeUpdate();
                loadProducts(products);
                table.refresh();
                showAlert("Успех", "Товар удалён");
            } catch (Exception ex) {
                showAlert("Ошибка", "Не удалось удалить");
            }
        });

        VBox formBox = new VBox(10,
                new Label("Добавление товара"), txtName, txtPrice, txtStock, txtCategory, txtDescription,
                btnChoosePhoto, photoLabel, btnAdd, new Separator(),
                new Label("Пополнение остатков"), txtRestockId, txtRestockQty, btnRestock, new Separator(), btnDelete);
        formBox.setPadding(new Insets(15));
        formBox.setStyle("-fx-background-color: #e8ddd0;");

        root.setCenter(table);
        root.setRight(formBox);

        Scene scene = new Scene(root, 1200, 750);
        stage.setScene(scene);
    }

    private void loadProducts(ObservableList<Product> list) {
        list.clear();
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "SELECT Код, Название, Цена, КоличествоНаСкладе FROM Товары";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("Код"),
                        rs.getString("Название"),
                        rs.getDouble("Цена"),
                        rs.getInt("КоличествоНаСкладе")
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

    public static class Product {
        private final int id; private final String name; private final double price; private int stock;
        public Product(int id, String name, double price, int stock) {
            this.id = id; this.name = name; this.price = price; this.stock = stock;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }
    }
}