package com.pluralsight;

import java.sql.*;

public class App {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/northwind";
        String user = "root";        // change to your MySQL username
        String password = "family123!"; // change to your MySQL password

        String sql = "SELECT ProductName FROM products"; // table/column names from Northwind DB

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String productName = rs.getString("ProductName");
                System.out.println(productName);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    }

