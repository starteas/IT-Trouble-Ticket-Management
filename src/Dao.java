package javaapplication1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Dao {
	// instance fields
	private final DBConnect dbConnect;
	Statement statement = null;

	// constructor
	public Dao() {
		dbConnect = new DBConnect();
	}

	public Connection getConnection() throws SQLException {
		return dbConnect.connect();
	}

	// CRUD implementation
	public void addUsers() {
		// add list of users from userlist.csv file to users table
		// variables for SQL Query inserts
		String sql;
		Statement statement;
		BufferedReader br;
		List<List<String>> array = new ArrayList<>(); // list to hold (rows & cols)

		// read data from file
		try {
			br = new BufferedReader(new FileReader(new File("./aadenso_users.csv")));

			String line;
			while ((line = br.readLine()) != null) {
				array.add(Arrays.asList(line.split(",")));
			}
		} catch (Exception e) {
			System.out.println("There was a problem loading the file");
		}

		try {
			// Setup the connection with the DB
			statement = getConnection().createStatement();

			// create loop to grab each array index containing a list of values
			// and PASS (insert) that data into your User table
			for (List<String> rowData : array) {

				sql = "insert into aadenso_users(uid,username,user,password) " + "values('" + rowData.get(0) + "'," + " '"
						+ rowData.get(1) + "','" + rowData.get(2) + "','" + rowData.get(3) + "');";
				statement.executeUpdate(sql);
			}
			System.out.println("Inserts completed in the given database...");

			// close statement object
			statement.close();

		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	//CRUD implementation
	public int insertRecords(String ticketName, String ticketDesc, String ticketStatus) {
		int id = 0;
		try {
			statement = getConnection().createStatement();
			statement.executeUpdate("Insert into aadenso_tickets" + "(user, ticket_desc, status) values(" + " '"
					+ ticketName + "','" + ticketDesc + "','" + ticketStatus + "')", Statement.RETURN_GENERATED_KEYS);

			// retrieve ticket id number newly auto generated upon record insertion
			ResultSet resultSet = null;
			resultSet = statement.getGeneratedKeys();
			if (resultSet.next()) {
				// retrieve first field in table
				id = resultSet.getInt(1);
			}

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return id;

	}

	public ResultSet readRecords() {
		ResultSet results = null;
		try {
			statement = getConnection().createStatement();
			results = statement.executeQuery("SELECT * FROM aadenso_tickets");
		} catch (SQLException e1) {
			e1.printStackTrace();
		}
		return results;
	}
	// continue coding for updateRecords implementation

	public void updateRecords(int ticketId, String ticketStatus, String solution) {
		try {
			statement = getConnection().createStatement();
			statement.executeUpdate("UPDATE aadenso_tickets SET status = '" + ticketStatus + "' WHERE tid = " + ticketId);
			statement.executeUpdate("UPDATE aadenso_tickets SET solution = '" + solution + "' WHERE tid = " + ticketId);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// continue coding for deleteRecords implementation
	public void deleteRecords(int ticketId) {
		try {
			statement = getConnection().createStatement();
			statement.executeUpdate("DELETE FROM aadenso_tickets WHERE tid = " + ticketId);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
