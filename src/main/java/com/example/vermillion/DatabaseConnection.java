package com.example.vermillion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=VermillionTouch;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "Sa_2024_vermillion";

    public static void main(String[] args) {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println(" Подключено к бд");

            String query = "SELECT * FROM Пользователи";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                String login = rs.getString("Логин");
                String role = rs.getString("Роль");
                System.out.println("Логин: " + login + ", Роль: " + role);
            }

            conn.close();
        } catch (Exception e) {
            System.err.println("Ошибка подключения:");
            e.printStackTrace();
        }
    }
}
