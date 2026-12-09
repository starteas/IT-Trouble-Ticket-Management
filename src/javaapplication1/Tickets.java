package javaapplication1;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

@SuppressWarnings("serial")
public class Tickets extends JFrame implements ActionListener {

	// class level member objects
	Dao dao = new Dao(); // for CRUD operations
	private final String currentUsername;
	private final boolean isAdmin;

	// Main menu object items
	private JMenu mnuFile = new JMenu("File");
	private JMenu mnuAdmin = new JMenu("Admin");
	private JMenu mnuTickets = new JMenu("Tickets");

	// Sub menu item objects for all Main menu item objects
	JMenuItem mnuItemExit;
	JMenuItem mnuItemCloseTicket;
	JMenuItem mnuItemDelete;
	JMenuItem mnuItemViewAllTickets;
	JMenuItem mnuItemUpdateSeverity;
	JMenuItem mnuItemOpenTicket;
	JMenuItem mnuItemViewTicket;
	JMenuItem mnuItemEditTicketDescription;

	public Tickets(boolean isAdmin, String username) {
		this.isAdmin = isAdmin;
		currentUsername = username;
		mnuAdmin.setVisible(isAdmin);
		createMenu();
		prepareGUI();

	}

	private void createMenu() {

		/* Initialize sub menu items **************************************/

		// initialize sub menu item for File main menu
		mnuItemExit = new JMenuItem("Exit");
		// add to File main menu item
		mnuFile.add(mnuItemExit);

		// initialize first sub menu items for Admin main menu
		mnuItemCloseTicket = new JMenuItem("Close Ticket");
		// add to Admin main menu item
		mnuAdmin.add(mnuItemCloseTicket);

		// initialize second sub menu items for Admin main menu
		mnuItemDelete = new JMenuItem("Delete Ticket");
		// add to Admin main menu item
		mnuAdmin.add(mnuItemDelete);

		mnuItemViewAllTickets = new JMenuItem("View All Tickets");
		//add to Admin main menu item
		mnuAdmin.add(mnuItemViewAllTickets);

		// initialize third sub menu items for Admin main menu
		mnuItemUpdateSeverity = new JMenuItem("Update Ticket Severity");
		//add to Admin main menu item
		mnuAdmin.add(mnuItemUpdateSeverity);

		// initialize first sub menu item for Tickets main menu
		mnuItemOpenTicket = new JMenuItem("Open Ticket");
		// add to Ticket Main menu item
		mnuTickets.add(mnuItemOpenTicket);

		// initialize second sub menu item for Tickets main menu
		mnuItemViewTicket = new JMenuItem("View Ticket");
		// add to Ticket Main menu item
		mnuTickets.add(mnuItemViewTicket);

		// initialize third sub menu item for Tickets main menu
		mnuItemEditTicketDescription = new JMenuItem("Edit My Ticket Description");
		// add to Ticket Main menu item
		mnuTickets.add(mnuItemEditTicketDescription);

		// initialize any more desired sub menu items below

		/* Add action listeners for each desired menu item *************/
		mnuItemExit.addActionListener(this);
		mnuItemCloseTicket.addActionListener(this);
		mnuItemDelete.addActionListener(this);
		mnuItemViewAllTickets.addActionListener(this);
		mnuItemUpdateSeverity.addActionListener(this);
		mnuItemOpenTicket.addActionListener(this);
		mnuItemViewTicket.addActionListener(this);
		mnuItemEditTicketDescription.addActionListener(this);
	}

	private void prepareGUI() {
		// create JMenu bar
		JMenuBar bar = new JMenuBar();
		bar.add(mnuFile); // add main menu items in order, to JMenuBar
		bar.add(mnuAdmin);
		bar.add(mnuTickets);
		Color backgroundColor = new Color(255,192,203); // light pink color
		// add menu bar components to frame
		setJMenuBar(bar);
		add(createWelcomePanel(), BorderLayout.CENTER);

		addWindowListener(new WindowAdapter() {
			// define a window close operation
			public void windowClosing(WindowEvent wE) {
				System.exit(0);
			}
		});
		// set frame options
		setSize(600, 450);
		getContentPane().setBackground(backgroundColor);
		setLocationRelativeTo(null);
		setVisible(true);
	}

	//Welcome panel with instructions for users and admins
	private JPanel createWelcomePanel() {
		Color backgroundColor = new Color(255,192,203); // light pink color
		JPanel panel = new JPanel(new BorderLayout(0, 16));
		panel.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));
		panel.setBackground(backgroundColor);

		JLabel greeting = new JLabel("Welcome, " + currentUsername + "!", SwingConstants.CENTER);
		greeting.setFont(greeting.getFont().deriveFont(Font.BOLD, 22f));
		panel.add(greeting, BorderLayout.NORTH);

		String instructions = "Welcome to the Trouble Ticket Program.\n\n"
				+ "Tickets menu\n"
				+ "- Open Ticket: describe an issue and choose its severity.\n"
				+ "- View Ticket: see tickets associated with your account.\n"
				+ "- Edit My Ticket Description: change the description of one of your tickets.\n\n";
		if (mnuAdmin.isVisible()) {
			instructions += "Admin menu\n"
					+ "- View All Tickets: see every ticket in the system.\n"
					+ "- Close Ticket: change a ticket's status and solution using its ID.\n"
					+ "- Update Ticket Severity: change a ticket's severity using its ID.\n"
					+ "- Delete Ticket: remove a ticket using its ID.\n\n";
		}
		instructions += "Choose an option from the menus above. Select File > Exit to close the program.";

		JTextArea helpText = new JTextArea(instructions);
		helpText.setEditable(false);
		helpText.setFocusable(false);
		helpText.setLineWrap(true);
		helpText.setWrapStyleWord(true);
		helpText.setOpaque(false);
		helpText.setFont(helpText.getFont().deriveFont(15f));
		panel.add(helpText, BorderLayout.CENTER);
		return panel;
	}

	@Override
	// Implementing the ActionListener interface for the menu items
	public void actionPerformed(ActionEvent e) {
		// Handle menu item actions based on the source of the event
		if (e.getSource() == mnuItemExit) {
			System.exit(0);
		} else if (e.getSource() == mnuItemOpenTicket) {

			String ticketDesc = JOptionPane.showInputDialog(null, "Enter a ticket description");
			if (ticketDesc == null) {
				return;
			}

			//Severity selection dialog with error handling for no selection
			JComboBox<String> severityOptions = new JComboBox<>(new String[] { "LOW", "MEDIUM", "HIGH" });
			severityOptions.setSelectedIndex(-1);
			int severityChoice = JOptionPane.showConfirmDialog(this, severityOptions,
					"Select ticket severity", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
			if (severityChoice != JOptionPane.OK_OPTION) {
				return;
			}

			String severity = (String) severityOptions.getSelectedItem();
			if (severity == null) {
				JOptionPane.showMessageDialog(this, "Please select a ticket severity.");
				return;
			}

			// insert ticket information to database
			try {
				int id = dao.insertRecords(currentUsername, ticketDesc, severity, "OPEN");
				if (id != 0) {
					System.out.println("Ticket ID : " + id + " created successfully!!!");
					JOptionPane.showMessageDialog(this,
							"Ticket id: " + id + " created for " + currentUsername);
				} else {
					JOptionPane.showMessageDialog(this, "Ticket was saved, but no generated ID was returned.");
				}
			} catch (SQLException ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "Could not save ticket: " + ex.getMessage(),
						"Database error", JOptionPane.ERROR_MESSAGE);
			}
		}
		//Error handling for viewing tickets, editing ticket descriptions, updating tickets, and deleting tickets
		else if (e.getSource() == mnuItemViewTicket || e.getSource() == mnuItemViewAllTickets) {
			try {
				displayTickets(e.getSource() == mnuItemViewAllTickets);
			} catch (SQLException ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "Could not load tickets: " + ex.getMessage(),
						"Database error", JOptionPane.ERROR_MESSAGE);
			}
		}
		//Editing ticket descriptions with error handling for invalid ticket IDs and empty descriptions
		else if (e.getSource() == mnuItemEditTicketDescription) {
			String idInput = JOptionPane.showInputDialog(this, "Enter the ID of your ticket to edit:");
			if (idInput == null) {
				return;
			}

			try {
				int ticketId = Integer.parseInt(idInput);
				JTextArea descriptionInput = new JTextArea(6, 30);
				descriptionInput.setLineWrap(true);
				descriptionInput.setWrapStyleWord(true);
				int choice = JOptionPane.showConfirmDialog(this, new JScrollPane(descriptionInput),
						"Enter the new ticket description", JOptionPane.OK_CANCEL_OPTION,
						JOptionPane.PLAIN_MESSAGE);
				if (choice != JOptionPane.OK_OPTION) {
					return;
				}

				String description = descriptionInput.getText().trim();
				if (description.isEmpty()) {
					JOptionPane.showMessageDialog(this, "Ticket description cannot be empty.");
					return;
				}

				boolean updated = dao.updateTicketDescriptionForUser(ticketId, currentUsername, description);
				JOptionPane.showMessageDialog(this,
						updated ? "Ticket description updated." : "No ticket found with that ID in your account.");
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Ticket ID must be a number.");
			} catch (SQLException ex) {
				JOptionPane.showMessageDialog(this, "Could not update ticket description: " + ex.getMessage(),
						"Database error", JOptionPane.ERROR_MESSAGE);
			}
		}
		// Closing tickets for admin users
		else if (e.getSource() == mnuItemCloseTicket && isAdmin) {
			String idInput = JOptionPane.showInputDialog(this, "Enter the ticket ID to update:");
			if (idInput == null) {
				return;
			}

			try {
				int ticketId = Integer.parseInt(idInput);
				String status = JOptionPane.showInputDialog(this, "Enter the new status:");
				if (status == null) {
					return;
				}

				String solution = JOptionPane.showInputDialog(this, "Enter the solution:");
				if (solution == null) {
					return;
				}

				boolean updated = dao.updateRecords(ticketId, status, solution);
				JOptionPane.showMessageDialog(this,
						updated ? "Ticket updated." : "No ticket found with that ID.");
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Ticket ID must be a number.");
			} catch (SQLException ex) {
				JOptionPane.showMessageDialog(this, "Could not update ticket: " + ex.getMessage(),
						"Database error", JOptionPane.ERROR_MESSAGE);
			}
		}
		// Admin updating ticket severity + Error handling for updating ticket severity
		else if (e.getSource() == mnuItemUpdateSeverity && isAdmin) {
			String idInput = JOptionPane.showInputDialog(this, "Enter the ticket ID to update:");
			if (idInput == null) {
				return;
			}

			try {
				int ticketId = Integer.parseInt(idInput);
				JComboBox<String> severityOptions = new JComboBox<>(new String[] { "LOW", "MEDIUM", "HIGH" });
				severityOptions.setSelectedIndex(-1);
				int choice = JOptionPane.showConfirmDialog(this, severityOptions,
						"Select the new ticket severity", JOptionPane.OK_CANCEL_OPTION,
						JOptionPane.QUESTION_MESSAGE);
				if (choice != JOptionPane.OK_OPTION) {
					return;
				}

				String severity = (String) severityOptions.getSelectedItem();
				if (severity == null) {
					JOptionPane.showMessageDialog(this, "Please select a ticket severity.");
					return;
				}

				boolean updated = dao.updateTicketSeverity(ticketId, severity);
				JOptionPane.showMessageDialog(this,
						updated ? "Ticket severity updated." : "No ticket found with that ID.");
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Ticket ID must be a number.");
			} catch (SQLException ex) {
				JOptionPane.showMessageDialog(this, "Could not update ticket severity: " + ex.getMessage(),
						"Database error", JOptionPane.ERROR_MESSAGE);
			}
		}
		else if (e.getSource() == mnuItemDelete) {
			String idInput = JOptionPane.showInputDialog(this, "Enter the ticket ID to delete:");
			if (idInput == null) {
				return;
			}
            // Error handling for deleting tickets
			try {
				int ticketId = Integer.parseInt(idInput);
				int confirm = JOptionPane.showConfirmDialog(this,
						"Delete ticket " + ticketId + "?",
						"Confirm deletion",
						JOptionPane.YES_NO_OPTION);

				if (confirm == JOptionPane.YES_OPTION) {
					boolean deleted = dao.deleteRecords(ticketId);
					JOptionPane.showMessageDialog(this,
							deleted ? "Ticket deleted." : "No ticket found with that ID.");
				}
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Ticket ID must be a number.");
			} catch (SQLException ex) {
				JOptionPane.showMessageDialog(this, "Could not delete ticket: " + ex.getMessage(),
						"Database error", JOptionPane.ERROR_MESSAGE);
			}
		}

	}
	// Method to display tickets in a JTable within a JScrollPane
	private void displayTickets(boolean allTickets) throws SQLException {
		JTable table = new JTable(allTickets ? dao.readRecords(): dao.readRecordsForUser(currentUsername));
		table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
		for (int column = 0; column < table.getColumnCount(); column++) {
			String columnName = table.getColumnName(column);
			if ("ticket_desc".equalsIgnoreCase(columnName)) {
				table.getColumnModel().getColumn(column).setPreferredWidth(260);
				table.getColumnModel().getColumn(column).setCellRenderer(new WrappingTextRenderer());
				
			} else if ("start_date".equalsIgnoreCase(columnName) || "end_date".equalsIgnoreCase(columnName)) {
				table.getColumnModel().getColumn(column).setPreferredWidth(130);
			} else if ("solution".equalsIgnoreCase(columnName)) {
				table.getColumnModel().getColumn(column).setPreferredWidth(180);
			} else {
				table.getColumnModel().getColumn(column).setPreferredWidth(90);
			}
		}
		// Adjust row heights to fit wrapped text in the ticket_desc column
		for (int row = 0; row < table.getRowCount(); row++) {
			int rowHeight = table.getRowHeight();
			for (int column = 0; column < table.getColumnCount(); column++) {
				Component cell = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
				rowHeight = Math.max(rowHeight, cell.getPreferredSize().height);
			}
			table.setRowHeight(row, rowHeight);
		}

		JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setPreferredSize(new java.awt.Dimension(1050, 500));

		if (table.getRowCount() == 0) {
			JOptionPane.showMessageDialog(this,
					allTickets ? "No tickets were found." : "No tickets were found for " + currentUsername + ".");
		} else {
			JOptionPane optionPane = new JOptionPane(scrollPane, JOptionPane.PLAIN_MESSAGE);
			JDialog dialog = optionPane.createDialog(this, allTickets ? "All Tickets" : "My Tickets");
			dialog.setModalityType(JDialog.ModalityType.MODELESS);
			dialog.setResizable(true);
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.pack();
			dialog.setLocationRelativeTo(this);
			dialog.setVisible(true);
		}
	}
	// Custom TableCellRenderer to wrap text in the ticket_desc column
	private static class WrappingTextRenderer extends JTextArea implements TableCellRenderer {
		private static final long serialVersionUID = 1L;

		WrappingTextRenderer() {
			setLineWrap(true);
			setWrapStyleWord(true);
			setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
		}
		// Implementing the TableCellRenderer interface
		@Override
		public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
				boolean hasFocus, int row, int column) {
			setText(value == null ? "" : value.toString());
			setFont(table.getFont());
			setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
			setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
			setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
			return this;
		}
	}

}
