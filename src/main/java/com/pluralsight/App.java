package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.util.Scanner;
import java.sql.*;

public class App {

    public static void main(String[] args) {

        // did we pass in a username and password?
        if (args.length != 2) {
            System.out.println("Application needs two args to run: A username and a password for the db");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        Scanner myScanner = new Scanner(System.in);


        try (
                BasicDataSource basicDataSource =new BasicDataSource()
                ){
            basicDataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
            basicDataSource.setUsername(username);
            basicDataSource.setPassword(password);


            while (true) {
                System.out.println("""
                        What do you want to do?
                            1) Display All Products
                            2) Display All Customers
                            3) Display All Categories
                            0) Exit the app
                        """);

                int choice = myScanner.nextInt();
                myScanner.nextLine(); // eat the newline

                switch (choice) {
                    case 1 -> displayAllProducts(basicDataSource);
                    case 2 -> displayAllCustomers(basicDataSource);
                    case 3 -> displayAllCategories(basicDataSource, myScanner);
                    case 0 -> {
                        System.out.println("Goodbye!");
                        System.exit(0);
                    }
                    default -> System.out.println("invalid choice");
                }
            }

        } catch (SQLException e) {
            System.out.println("Could not connect to DB");
            System.exit(1);
        }
    }

    // EX 1–2: all products
    public static void displayAllProducts(BasicDataSource basicDataSource) {

        try (
                Connection connection = basicDataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement("""
                        SELECT
                            ProductID,
                            ProductName,
                            UnitPrice,
                            UnitsInStock
                        FROM
                            Products P
                            Join Categories C ON C.CategoryID
                        ORDER BY
                            ProductName
                        """)
        ) {
            // nested try-with-resources for the ResultSet
            try (ResultSet results = preparedStatement.executeQuery()) {
                printResults(results);
            } catch (SQLException e) {
                System.out.println("Problem reading product results");
            }

        } catch (SQLException e) {
            System.out.println("Could not get all the products");
        }
    }

    // EX 3: all customers ordered by country
    public static void displayAllCustomers(BasicDataSource basicDataSource) {

        try (
                Connection connection = basicDataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement("""
                        SELECT
                            ContactName,
                            CompanyName,
                            City,
                            Country,
                            Phone
                        FROM
                            Customers
                        ORDER BY
                            Country
                        """)
        ) {

            try (ResultSet results = preparedStatement.executeQuery()) {
                printResults(results);
            } catch (SQLException e) {
                System.out.println("Problem reading customer results");
            }

        } catch (SQLException e) {
            System.out.println("Could not get all the customers");
        }
    }

    // EX 4: show categories, then products for chosen category
    public static void displayAllCategories(Connection connection, Scanner myScanner) {

        // first query: list all categories
        try (
                PreparedStatement preparedStatement = connection.prepareStatement("""
                        SELECT
                            CategoryID,
                            CategoryName
                        FROM
                            Categories
                        ORDER BY
                            CategoryID
                        """)
        ) {

            try (ResultSet results = preparedStatement.executeQuery()) {
                System.out.println("All Categories:");
                printResults(results);
            } catch (SQLException e) {
                System.out.println("Problem reading category results");
            }

        } catch (SQLException e) {
            System.out.println("Could not get all the categories");
            return;
        }

        // nested regular try block: get user input and run a second query
        try {
            System.out.print("Enter a category id to view products: ");
            int categoryId = myScanner.nextInt();
            myScanner.nextLine(); // eat newline

            // second query inside another try-with-resources
            try (
                    PreparedStatement productStmt = connection.prepareStatement("""
                            SELECT
                                ProductID,
                                ProductName,
                                UnitPrice,
                                UnitsInStock
                            FROM
                                Products
                            WHERE
                                CategoryID = ?
                            ORDER BY
                                ProductName
                            """)
            ) {
                productStmt.setInt(1, categoryId);

                try (ResultSet productResults = productStmt.executeQuery()) {
                    System.out.println("\nProducts in selected category:");
                    printResults(productResults);
                } catch (SQLException e) {
                    System.out.println("Problem reading products for that category");
                }

            } catch (SQLException e) {
                System.out.println("Could not get products for that category");
            }

        } catch (Exception e) {
            System.out.println("Invalid category id.");
            myScanner.nextLine(); // clear bad input if needed
        }
    }


    public static void printResults(ResultSet results) throws SQLException {
        ResultSetMetaData metaData = results.getMetaData();
        int columnCount = metaData.getColumnCount();

        while (results.next()) {

            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                String value = results.getString(i);
                System.out.println(columnName + ": " + value);
            }

            System.out.println("-------------------------------------------");
            System.out.println();
        }
    }

}
