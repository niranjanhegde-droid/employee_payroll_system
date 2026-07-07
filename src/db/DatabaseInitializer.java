package db;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initializeDatabase() {

        try {

            Connection con = DBConnection.getConnection();

            Statement st = con.createStatement();

            // Employee Table
            st.execute("""
                CREATE TABLE IF NOT EXISTS employee(
                    employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    department TEXT NOT NULL,
                    designation TEXT NOT NULL,
                    email TEXT UNIQUE,
                    phone TEXT,
                    basic_salary REAL NOT NULL
                );
            """);

            // Payroll Table
            st.execute("""
                CREATE TABLE IF NOT EXISTS payroll(
                    payroll_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    employee_id INTEGER,
                    month TEXT,
                    hra REAL,
                    da REAL,
                    pf REAL,
                    tax REAL,
                    net_salary REAL,
                    FOREIGN KEY(employee_id)
                    REFERENCES employee(employee_id)
                );
            """);

            System.out.println("Database Initialized Successfully.");

        } catch (Exception e) {

            e.printStackTrace();

        }

    }

}