package com.example.vermillion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {

    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=VermillionTouch;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "Sa_2024_vermillion";

    // Метод для подключения к БД
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Проверка логина и пароля
    public static String checkLogin(String login, String password) {
        String sql = "SELECT Роль FROM Пользователи WHERE Логин = ? AND Пароль = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, login);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("Роль");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Регистрация нового клиента
    public static boolean registerClient(String login, String password, String name, String phone) {
        String checkSql = "SELECT COUNT(*) FROM Пользователи WHERE Логин = ?";
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, login);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                return false;
            }

            conn.setAutoCommit(false);

            String insertUser = "INSERT INTO Пользователи (Логин, Пароль, Роль) VALUES (?, ?, 'клиент')";
            try (PreparedStatement userStmt = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                userStmt.setString(1, login);
                userStmt.setString(2, password);
                userStmt.executeUpdate();

                ResultSet generatedKeys = userStmt.getGeneratedKeys();
                int userId = -1;
                if (generatedKeys.next()) {
                    userId = generatedKeys.getInt(1);
                }

                String insertClient = "INSERT INTO Клиенты (КодПользователя, Имя, Телефон) VALUES (?, ?, ?)";
                try (PreparedStatement clientStmt = conn.prepareStatement(insertClient)) {
                    clientStmt.setInt(1, userId);
                    clientStmt.setString(2, name);
                    clientStmt.setString(3, phone);
                    clientStmt.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    // Получить записи клиента по его логину
    public static String getClientAppointments(String login) {
        StringBuilder result = new StringBuilder();
        String sql =
                "SELECT Записи.Код, Клиенты.Имя AS Клиент, Мастера.Имя AS Мастер, " +
                        "Услуги.Название AS Услуга, Записи.ДатаВремя, Записи.Статус, Записи.ЗаметкиМастера " +
                        "FROM Записи " +
                        "JOIN Клиенты ON Записи.КодКлиента = Клиенты.Код " +
                        "JOIN Пользователи ON Клиенты.КодПользователя = Пользователи.Код " +
                        "JOIN Мастера ON Записи.КодМастера = Мастера.Код " +
                        "JOIN Услуги ON Записи.КодУслуги = Услуги.Код " +
                        "WHERE Пользователи.Логин = ? " +
                        "ORDER BY Записи.ДатаВремя DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, login);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                result.append("Запись #").append(rs.getInt("Код")).append("\n");
                result.append("Мастер: ").append(rs.getString("Мастер")).append("\n");
                result.append("Услуга: ").append(rs.getString("Услуга")).append("\n");
                result.append("Дата/время: ").append(rs.getString("ДатаВремя")).append("\n");
                result.append("Статус: ").append(rs.getString("Статус")).append("\n");
                if (rs.getString("ЗаметкиМастера") != null) {
                    result.append("   Заметки мастера: ").append(rs.getString("ЗаметкиМастера")).append("\n");
                }
                result.append("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~\n");
            }

            if (result.length() == 0) {
                return "У вас пока нет записей.";
            }
            return result.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "Ошибка при загрузке записей: " + e.getMessage();
        }
    }
    // Публичный метод для получения соединения (обёртка над приватным)
    public static Connection getPublicConnection() throws SQLException {
        return getConnection();
    }

    // Получить Код клиента по логину
    public static int getClientIdByLogin(String login) {
        String sql = "SELECT Клиенты.Код FROM Клиенты JOIN Пользователи ON Клиенты.КодПользователя = Пользователи.Код WHERE Пользователи.Логин = ?";
        try (Connection conn = getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("Код");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }


    public static boolean hasReview(int appointmentId) {
        String sql = "SELECT COUNT(*) FROM Отзывы WHERE КодЗаписи = ?";
        try (Connection conn = getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, appointmentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // Получить Код мастера по логину
    public static int getMasterIdByLogin(String login) {
        String sql = "SELECT Код FROM Мастера WHERE КодПользователя = (SELECT Код FROM Пользователи WHERE Логин = ?)";
        try (Connection conn = getPublicConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("Код");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

}