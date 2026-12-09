package javaapplication1;

import java.sql.Connection;
import java.sql.DriverManager; 
import java.sql.SQLException;
//This is the DBConnect class
//It is the source of our database connection
public class DBConnect {
 
    // Code database URL
    static final String DB_URL = "jdbc:mysql://www.papademas.net:3307/tickets?autoReconnect=true&useSSL=false";

    // Database credentials
    static final String USER = "fp411", PASS = "411";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

}
