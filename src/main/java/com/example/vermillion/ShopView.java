package com.example.vermillion;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ShopView {

    private final Stage stage;
    private final int clientId;
    private static final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    private TabPane tabPane;
    private VBox cartContainer;
    private Label totalLabel;
    private TextField addressField;
    private Button orderButton;
    private CheckBox payCheckBox;

    public ShopView(Stage parentStage, int clientId) {
        this.stage = new Stage();
        this.clientId = clientId;
        stage.initOwner(parentStage);
        stage.setTitle("Магазин - Vermillion Touch");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f9f6f2;");

        Label titleLabel = new Label("Добро пожаловать в магазин!");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 20; -fx-text-fill: #5a3e2b;");
        root.setTop(titleLabel);

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab productsTab = new Tab("Товары");
        productsTab.setClosable(false);
        productsTab.setContent(createProductsTab());

        Tab cartTab = new Tab("Корзина");
        cartTab.setClosable(false);
        cartTab.setContent(createCartTab());

        tabPane.getTabs().addAll(productsTab, cartTab);

        root.setCenter(tabPane);

        updateCartTab();

        Scene scene = new Scene(root, 1000, 700);
        stage.setScene(scene);
    }

    private VBox createProductsTab() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setAlignment(Pos.TOP_CENTER);

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        Label searchLabel = new Label("Поиск:");
        TextField searchField = new TextField();
        searchField.setPromptText("Название товара");
        Button searchButton = new Button("Найти");
        Button clearButton = new Button("Сброс");
        searchBox.getChildren().addAll(searchLabel, searchField, searchButton, clearButton);

        VBox cardsContainer = new VBox(15);
        cardsContainer.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f9f6f2; -fx-background-color: #f9f6f2;");

        loadProducts(cardsContainer, null);

        searchButton.setOnAction(e -> {
            String query = searchField.getText().trim();
            loadProducts(cardsContainer, query.isEmpty() ? null : query);
        });

        clearButton.setOnAction(e -> {
            searchField.clear();
            loadProducts(cardsContainer, null);
        });

        VBox result = new VBox(10, searchBox, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        return result;
    }

    private void loadProducts(VBox container, String searchQuery) {
        container.getChildren().clear();
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql;
            PreparedStatement stmt;
            if (searchQuery == null || searchQuery.isEmpty()) {
                sql = "SELECT Код, Название, Описание, Цена, КоличествоНаСкладе, ПутьКФото FROM Товары WHERE КоличествоНаСкладе > 0";
                stmt = conn.prepareStatement(sql);
            } else {
                sql = "SELECT Код, Название, Описание, Цена, КоличествоНаСкладе, ПутьКФото FROM Товары WHERE Название LIKE ? AND КоличествоНаСкладе > 0";
                stmt = conn.prepareStatement(sql);
                stmt.setString(1, "%" + searchQuery + "%");
            }
            ResultSet rs = stmt.executeQuery();
            boolean hasProducts = false;
            while (rs.next()) {
                hasProducts = true;
                VBox card = createProductCard(
                        rs.getInt("Код"),
                        rs.getString("Название"),
                        rs.getString("Описание"),
                        rs.getDouble("Цена"),
                        rs.getInt("КоличествоНаСкладе"),
                        rs.getString("ПутьКФото")
                );
                container.getChildren().add(card);
            }
            if (!hasProducts) {
                Label emptyLabel = new Label("Товары не найдены");
                emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #aa9a8a; -fx-padding: 40;");
                container.getChildren().add(emptyLabel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private VBox createProductCard(int id, String name, String description, double price, int stock, String photoPath) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));
        card.setMaxWidth(600);
        card.setPrefWidth(600);

        HBox topBox = new HBox(15);
        topBox.setAlignment(Pos.CENTER_LEFT);

        ImageView imageView = new ImageView();
        if (photoPath != null && !photoPath.isEmpty()) {
            try {
                File file = new File(photoPath);
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString(), 100, 100, true, true);
                    imageView.setImage(image);
                }
            } catch (Exception e) {
                imageView = null;
            }
        }
        if (imageView == null) {
            imageView = new ImageView();
            imageView.setFitWidth(100);
            imageView.setFitHeight(100);
        }

        VBox infoBox = new VBox(5);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #3a2a1a;");

        Label priceLabel = new Label("Цена: " + price + " руб.");
        priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label stockLabel = new Label("В наличии: " + stock + " шт.");
        stockLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        if (description != null && !description.isEmpty()) {
            Label descLabel = new Label(description);
            descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #aa9a8a;");
            descLabel.setWrapText(true);
            infoBox.getChildren().add(descLabel);
        }

        infoBox.getChildren().addAll(nameLabel, priceLabel, stockLabel);
        topBox.getChildren().addAll(imageView, infoBox);

        Spinner<Integer> quantitySpinner = new Spinner<>(1, stock, 1);
        quantitySpinner.setEditable(true);
        Button addToCartButton = new Button("В корзину");
        addToCartButton.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #5a3e2b; -fx-font-size: 14px; -fx-padding: 8 15; -fx-background-radius: 8;");

        addToCartButton.setOnAction(e -> {
            int quantity = quantitySpinner.getValue();
            addToCart(id, name, price, quantity);
            showAlert("Добавлено", name + " добавлен в корзину");
            updateCartTab();
        });

        card.getChildren().addAll(topBox, new HBox(10, quantitySpinner, addToCartButton));
        return card;
    }

    private void addToCart(int productId, String name, double price, int quantity) {
        for (CartItem item : cartItems) {
            if (item.getProductId() == productId) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        cartItems.add(new CartItem(productId, name, price, quantity));
    }

    private VBox createCartTab() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setAlignment(Pos.TOP_CENTER);

        cartContainer = new VBox(15);
        cartContainer.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(cartContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f9f6f2; -fx-background-color: #f9f6f2;");
        scrollPane.setPrefHeight(400);

        totalLabel = new Label("Итого: 0 руб.");
        totalLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #3a2a1a;");

        addressField = new TextField();
        addressField.setPromptText("Адрес доставки");
        addressField.setPrefWidth(400);
        addressField.setStyle("-fx-padding: 8; -fx-font-size: 14px;");

        payCheckBox = new CheckBox("Я подтверждаю онлайн-оплату");
        payCheckBox.setStyle("-fx-font-size: 14px;");

        orderButton = new Button("Оформить заказ");
        orderButton.setStyle("-fx-background-color: #d4c5b0; -fx-text-fill: #5a3e2b; -fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 8;");
        orderButton.disableProperty().bind(payCheckBox.selectedProperty().not());

        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-font-size: 14px;");

        orderButton.setOnAction(e -> placeOrder(resultLabel));

        VBox formBox = new VBox(10, new Label("Адрес доставки:"), addressField, payCheckBox, orderButton, resultLabel);
        formBox.setAlignment(Pos.CENTER_LEFT);

        container.getChildren().addAll(scrollPane, totalLabel, formBox);
        return container;
    }

    private void updateCartTab() {
        if (cartContainer == null) return;

        cartContainer.getChildren().clear();
        double total = 0;

        for (CartItem item : cartItems) {
            total += item.getPrice() * item.getQuantity();
            VBox card = createCartItemCard(item);
            cartContainer.getChildren().add(card);
        }

        totalLabel.setText("Итого: " + total + " руб.");

        if (tabPane != null && tabPane.getTabs().size() > 1) {
            int count = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
            tabPane.getTabs().get(1).setText("Корзина (" + count + ")");
        }

        if (cartItems.isEmpty()) {
            Label emptyLabel = new Label("Корзина пуста");
            emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #aa9a8a; -fx-padding: 40;");
            cartContainer.getChildren().add(emptyLabel);
        }
    }

    private VBox createCartItemCard(CartItem item) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));
        card.setMaxWidth(600);
        card.setPrefWidth(600);

        HBox topBox = new HBox(15);
        topBox.setAlignment(Pos.CENTER_LEFT);

        // Загружаем фото товара
        ImageView imageView = new ImageView();
        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            String sql = "SELECT ПутьКФото FROM Товары WHERE Код = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, item.getProductId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String photoPath = rs.getString("ПутьКФото");
                if (photoPath != null && !photoPath.isEmpty()) {
                    File file = new File(photoPath);
                    if (file.exists()) {
                        Image image = new Image(file.toURI().toString(), 100, 100, true, true);
                        imageView.setImage(image);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);

        VBox infoBox = new VBox(5);
        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #3a2a1a;");

        Label priceLabel = new Label("Цена: " + item.getPrice() + " руб.");
        priceLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label quantityLabel = new Label("Количество: " + item.getQuantity());
        quantityLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #5a4a3a;");

        Label totalLabel = new Label("Сумма: " + (item.getPrice() * item.getQuantity()) + " руб.");
        totalLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #3a2a1a;");

        infoBox.getChildren().addAll(nameLabel, priceLabel, quantityLabel, totalLabel);

        Button removeButton = new Button("Удалить");
        removeButton.setStyle("-fx-background-color: #e8b4b4; -fx-text-fill: #5a2a2a; -fx-font-size: 12px; -fx-padding: 5 12; -fx-background-radius: 8;");
        removeButton.setOnAction(e -> {
            cartItems.remove(item);
            updateCartTab();
        });

        VBox rightBox = new VBox(5, removeButton);
        rightBox.setAlignment(Pos.CENTER_RIGHT);

        topBox.getChildren().addAll(imageView, infoBox, rightBox);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        card.getChildren().add(topBox);
        return card;
    }

    private void placeOrder(Label resultLabel) {
        String address = addressField.getText().trim();
        if (address.isEmpty()) {
            resultLabel.setText("Введите адрес доставки");
            resultLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        if (cartItems.isEmpty()) {
            resultLabel.setText("Корзина пуста");
            resultLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        double total = cartItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();

        try (Connection conn = DatabaseHelper.getPublicConnection()) {
            conn.setAutoCommit(false);

            String orderSql = "INSERT INTO Заказы (КодКлиента, АдресДоставки, ОбщаяСумма, Статус, СпособОплаты) VALUES (?, ?, ?, 'оплачен', 'онлайн')";
            PreparedStatement orderStmt = conn.prepareStatement(orderSql, PreparedStatement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, clientId);
            orderStmt.setString(2, address);
            orderStmt.setDouble(3, total);
            orderStmt.executeUpdate();

            ResultSet rs = orderStmt.getGeneratedKeys();
            int orderId = rs.next() ? rs.getInt(1) : -1;

            String itemSql = "INSERT INTO ТоварыВЗаказе (КодЗаказа, КодТовара, Количество, Цена) VALUES (?, ?, ?, ?)";
            String updateStockSql = "UPDATE Товары SET КоличествоНаСкладе = КоличествоНаСкладе - ? WHERE Код = ?";

            for (CartItem item : cartItems) {
                PreparedStatement itemStmt = conn.prepareStatement(itemSql);
                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, item.getProductId());
                itemStmt.setInt(3, item.getQuantity());
                itemStmt.setDouble(4, item.getPrice());
                itemStmt.executeUpdate();

                PreparedStatement stockStmt = conn.prepareStatement(updateStockSql);
                stockStmt.setInt(1, item.getQuantity());
                stockStmt.setInt(2, item.getProductId());
                stockStmt.executeUpdate();
            }

            conn.commit();

            resultLabel.setText("Заказ оформлен! Спасибо за покупку.");
            resultLabel.setStyle("-fx-text-fill: green;");
            cartItems.clear();
            updateCartTab();
            addressField.clear();
            payCheckBox.setSelected(false);
        } catch (Exception ex) {
            ex.printStackTrace();
            resultLabel.setText("Ошибка: " + ex.getMessage());
            resultLabel.setStyle("-fx-text-fill: red;");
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

    public static class CartItem {
        private final SimpleIntegerProperty productId;
        private final SimpleStringProperty name;
        private final SimpleDoubleProperty price;
        private SimpleIntegerProperty quantity;

        public CartItem(int productId, String name, double price, int quantity) {
            this.productId = new SimpleIntegerProperty(productId);
            this.name = new SimpleStringProperty(name);
            this.price = new SimpleDoubleProperty(price);
            this.quantity = new SimpleIntegerProperty(quantity);
        }

        public int getProductId() { return productId.get(); }
        public String getName() { return name.get(); }
        public double getPrice() { return price.get(); }
        public int getQuantity() { return quantity.get(); }
        public void setQuantity(int q) { quantity.set(q); }
    }
}