package com.pluralsight;
import java.sql.*;
import java.util.Scanner;

public class App {


    private static final String URL = "jdbc:mysql://localhost:3306/northwind";
    private static final String USER = "root";
    private static final String PASSWORD = "family123!";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\nWhat do you want to do?");
            System.out.println("1) Display all products");
            System.out.println("2) Display all customers");
            System.out.println("3) Display all categories");
            System.out.println("0) Exit");
            System.out.print("Select an option: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    displayProducts();
                    break;
                case "2":
                    displayCustomers();
                    break;
                case "3":
                    displayCategoriesAndThenProducts(sc);  // Exercise 4
                    break;
                case "0":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid selection, try again.\n");
            }
        }
    }


    private static void displayProducts() {

        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM products";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("ProductID");
                String name = rs.getString("ProductName");
                double price = rs.getDouble("UnitPrice");
                int stock = rs.getInt("UnitsInStock");

                System.out.println("Product Id: " + id);
                System.out.println("Name:       " + name);
                System.out.println("Price:      " + String.format("%.2f", price));
                System.out.println("Stock:      " + stock);
                System.out.println("-------------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private static void displayCustomers() {

        String sql = "SELECT ContactName, CompanyName, City, Country, Phone " +
                "FROM customers ORDER BY Country";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                System.out.println("Contact Name: " + rs.getString("ContactName"));
                System.out.println("Company:      " + rs.getString("CompanyName"));
                System.out.println("City:         " + rs.getString("City"));
                System.out.println("Country:      " + rs.getString("Country"));
                System.out.println("Phone:        " + rs.getString("Phone"));
                System.out.println("----------------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private static void displayCategoriesAndThenProducts(Scanner sc) {

        String sql = "SELECT CategoryID, CategoryName FROM categories ORDER BY CategoryID";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\nCATEGORIES");
            System.out.println("-------------------------");

            while (rs.next()) {
                int id = rs.getInt("CategoryID");
                String name = rs.getString("CategoryName");

                System.out.println("Category Id: " + id);
                System.out.println("Name:        " + name);
                System.out.println("-------------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }


        System.out.print("Enter a category id to view products: ");
        String input = sc.nextLine();

        int categoryId;
        try {
            categoryId = Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            System.out.println("That wasn't a valid number.");
            return;
        }

        displayProductsByCategory(categoryId);
    }


    private static void displayProductsByCategory(int categoryId) {

        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock " +
                "FROM products WHERE CategoryID = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\nPRODUCTS IN CATEGORY " + categoryId);
            System.out.println("--------------------------------------");

            while (rs.next()) {
                int id = rs.getInt("ProductID");
                String name = rs.getString("ProductName");
                double price = rs.getDouble("UnitPrice");
                int stock = rs.getInt("UnitsInStock");

                System.out.println("Product Id: " + id);
                System.out.println("Name:       " + name);
                System.out.println("Price:      " + String.format("%.2f", price));
                System.out.println("Stock:      " + stock);
                System.out.println("--------------------------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }
}
