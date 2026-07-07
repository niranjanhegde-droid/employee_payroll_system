package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:sqlite:database/payroll.db";

    private static Connection connection;

    public static Connection getConnection() {

        try {

            if (connection == null || connection.isClosed()) {

                connection = DriverManager.getConnection(URL);

                System.out.println("Database Connected Successfully.");

            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

        return connection;

    }

}