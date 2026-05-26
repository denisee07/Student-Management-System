package com.example.studentapp;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection connect() {
        try {
            return DriverManager.getConnection(
                    "jdbc:postgresql://db.srjpjdojlljilbvrrnqu.supabase.co:5432/postgres?sslmode=require",
                    "postgres",
                    "workshoptarlet07"
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
