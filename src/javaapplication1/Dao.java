package javaapplication1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.table.DefaultTableModel;

public class Dao {
	// instance fields
	private final DBConnect dbConnect;
	private static final String TICKET_SELECT = "SELECT tid, `user`, ticket_desc, "
			+ "DATE_FORMAT(start_date, '%Y-%m-%d %H:%i:%s') AS start_date, "
			+ "DATE_FORMAT(end_date, '%Y-%m-%d %H:%i:%s') AS end_date, "
			+ "severity, status, solution FROM aadenso_tickets";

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
	public int insertRecords(String ticketUsername, String ticketDesc, String severity, String ticketStatus)
			throws SQLException {
		String lockName = "aadenso_tickets_tid_insert_lock";
		try (Connection connection = getConnection()) {
			boolean lockAcquired = false;
			try {
				try (PreparedStatement acquireLock = connection.prepareStatement("SELECT GET_LOCK(?, 10)")) {
					acquireLock.setString(1, lockName);
					try (ResultSet resultSet = acquireLock.executeQuery()) {
						if (!resultSet.next() || resultSet.getInt(1) != 1) {
							throw new SQLException("Could not acquire the ticket ID lock.");
						}
						lockAcquired = true;
					}
				}

				int ticketId;
				try (Statement query = connection.createStatement();
						ResultSet resultSet = query.executeQuery(
								"SELECT COALESCE(MAX(tid), 0) + 1 FROM aadenso_tickets")) {
					resultSet.next();
					ticketId = resultSet.getInt(1);
				}

				String sql = "INSERT INTO aadenso_tickets "
						+ "(tid, `user`, ticket_desc, start_date, end_date, severity, status, solution) "
						+ "VALUES (?, ?, ?, CURRENT_TIMESTAMP, '0000-00-00 00:00:00', ?, ?, ?)";
				try (PreparedStatement insert = connection.prepareStatement(sql)) {
					insert.setInt(1, ticketId);
					insert.setString(2, ticketUsername);
					insert.setString(3, ticketDesc);
					insert.setString(4, severity);
					insert.setString(5, ticketStatus);
					insert.setString(6, "");
					insert.executeUpdate();
				}
				return ticketId;
			} finally {
				if (lockAcquired) {
					try (PreparedStatement releaseLock = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
						releaseLock.setString(1, lockName);
						releaseLock.executeQuery().close();
					}
				}
			}
		}
	}

	public DefaultTableModel readRecords() throws SQLException {
		try (Connection connection = getConnection();
				Statement query = connection.createStatement();
				ResultSet results = query.executeQuery(TICKET_SELECT)) {
			return ticketsJTable.buildTableModel(results);
		}
	}

	public DefaultTableModel readRecordsForUser(String username) throws SQLException {
		String sql = TICKET_SELECT + " WHERE `user` = ?";
		try (Connection connection = getConnection();
				PreparedStatement query = connection.prepareStatement(sql)) {
			query.setString(1, username);
			try (ResultSet results = query.executeQuery()) {
				return ticketsJTable.buildTableModel(results);
			}
		}
	}

	public boolean updateRecords(int ticketId, String ticketStatus, String solution) throws SQLException {
		String sql = "UPDATE aadenso_tickets SET start_date = start_date, status = ?, solution = ?, "
				+ "end_date = CASE WHEN UPPER(TRIM(?)) = 'CLOSED' "
				+ "THEN CURRENT_TIMESTAMP ELSE end_date END WHERE tid = ?";
		try (Connection connection = getConnection();
				PreparedStatement update = connection.prepareStatement(sql)) {
			update.setString(1, ticketStatus);
			update.setString(2, solution);
			update.setString(3, ticketStatus);
			update.setInt(4, ticketId);
			return update.executeUpdate() > 0;
		}
	}

	public boolean updateTicketDescriptionForUser(int ticketId, String username, String description)
			throws SQLException {
		String sql = "UPDATE aadenso_tickets SET ticket_desc = ? WHERE tid = ? AND `user` = ?";
		try (Connection connection = getConnection();
				PreparedStatement update = connection.prepareStatement(sql)) {
			update.setString(1, description);
			update.setInt(2, ticketId);
			update.setString(3, username);
			return update.executeUpdate() > 0;
		}
	}

	public boolean updateTicketSeverity(int ticketId, String severity) throws SQLException {
		String sql = "UPDATE aadenso_tickets SET severity = ? WHERE tid = ?";
		try (Connection connection = getConnection();
				PreparedStatement update = connection.prepareStatement(sql)) {
			update.setString(1, severity);
			update.setInt(2, ticketId);
			return update.executeUpdate() > 0;
		}
	}

	public boolean deleteRecords(int ticketId) throws SQLException {
		String sql = "DELETE FROM aadenso_tickets WHERE tid = ?";
		try (Connection connection = getConnection();
				PreparedStatement delete = connection.prepareStatement(sql)) {
			delete.setInt(1, ticketId);
			return delete.executeUpdate() > 0;
		}
	}
}