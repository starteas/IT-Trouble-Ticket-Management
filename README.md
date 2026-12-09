# IT Trouble Ticket Management

A Java Swing desktop application for creating and managing IT support tickets. Users can log in, submit tickets with a description and severity, view tickets associated with their account, and update descriptions on their own tickets. Administrators can also update ticket severity, view all tickets, update ticket status and solutions, and delete tickets.

Ticket records are stored in a MySQL database and displayed in sortable-style JTable views. New tickets include a start date, an open status, and a blank solution; closing a ticket records its end date.

## Project structure

- `src/javaapplication1/` - Java application source files
- `lib/` - MySQL Connector/J dependency

The application entry point is `javaapplication1.Login`.

## Application Users
You can find a list of available users in `aadenso_users.csv`
