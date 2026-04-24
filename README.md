Chandigarh University
Department of Computer Science and Engineering
Project Report
Internship Application Tracker
A Java Swing Desktop Application
Name Saakchhi Anand
UID 24BCS10185
Name Kadri Rida Shakeel
UID 24BCS12217
Section 611-A
1. Introduction
Applying for internships is something every computer science student goes through. But
keeping track of where you applied, what stage each application is at, and when to follow up is
harder than it looks. Most students end up using a notes app, a rough spreadsheet, or just trying
to remember everything.
This project is a desktop application built in Java that solves exactly this problem. It gives you
one place to log all your internship applications, update their status as things move forward, and
see everything clearly in a table. No clutter, no confusion. Just a simple tool that actually helps.
The application is built using Java Swing for the graphical interface and uses file handling to
save your data so it is still there the next time you open the program.
2. Objective
The main objective of this project is to build a working desktop application that helps students
manage their internship applications. Specifically, the project aims to:
• Give students a clean interface to add and view internship applications
• Allow updating the status of each application as it progresses
• Support filtering applications by their current status
• Save all data to a file so nothing is lost when the program is closed
• Practice core Java concepts like OOP, Swing GUI, file I/O, and collections
The project is intentionally kept to a reasonable scope so that everything in it actually works well
rather than having too many features that are half-finished.
3. Features
The following features are included in the application:
3.1 Add New Application
A form where the user fills in the company name, the role they applied for, the date of
application, and any notes they want to remember. All fields are validated so blank entries are
not accepted.
3.2 View All Applications
All applications are displayed in a table with columns for company name, role, date applied,
current status, and notes. The table updates live whenever a new entry is added or an existing
one is edited.
3.3 Update Status
Each application can be set to one of four statuses: Applied, Interview, Rejected, or Offer. The
user can select any row in the table and change its status using a dropdown. Status values are
handled using Java enums.
3.4 Filter by Status
A dropdown at the top of the screen lets the user filter applications by status. For example,
selecting Interview will show only the applications currently at that stage. This makes it easy to
focus on what needs attention.
3.5 Delete Application
The user can remove any application from the list by selecting it and clicking the delete button.
A confirmation dialog appears before the entry is removed to avoid accidental deletions.
3.6 Data Persistence
All application data is saved to a local file when the program closes and loaded back when it
opens again. This is handled using Java's ObjectOutputStream and ObjectInputStream so the
data survives between sessions.
4. Technologies and Concepts Used
Java Concept Where It Is Used
Classes and Objects Application class holds company, role, date,
status, and notes
Enums Status values: APPLIED, INTERVIEW,
REJECTED, OFFER
ArrayList Stores the list of all applications in memory
Java Swing JFrame, JTable, JDialog, JComboBox,
JTextField, JButton
ActionListener Handles button clicks for add, edit, delete, and
filter
File I/O ObjectOutputStream and ObjectInputStream for
saving and loading data
Exception Handling Try/catch blocks for file operations and input
validation
Comparator Sorting applications by date applied
Stream API Filtering the application list by status
java.time.LocalDate Storing and displaying dates in a readable
format
5. System Design
5.1 Project Structure
The project is divided into the following classes:
Class Name Purpose
Main.java Entry point of the application. Launches the main window.
Application.java Data model class. Holds all details of one internship application.
Status.java Enum class with values: APPLIED, INTERVIEW, REJECTED, OFFER.
ApplicationManager.java Manages the ArrayList of applications. Handles add, delete, filter, and
sort.
FileHandler.java Handles saving the list to a file and loading it back on startup.
MainWindow.java The main JFrame. Contains the JTable, filter dropdown, and action
buttons.
AddEditDialog.java A JDialog that opens when adding a new application or editing an
existing one.
5.2 Data Flow
When the user adds a new application, the form data from AddEditDialog is passed to
ApplicationManager which adds it to the ArrayList. MainWindow then refreshes the JTable to
show the updated list. When the program closes, FileHandler writes the ArrayList to a file. When
it opens again, FileHandler reads the file and loads the data back into ApplicationManager.
5.3 Status Management
Application status is handled using a Java enum called Status. This ensures that only valid
status values can be assigned and makes comparisons straightforward. The JComboBox in
both the main window and the edit dialog is populated directly from the enum values.
5.4 Filtering Logic
When the user selects a status from the filter dropdown, the Stream API is used to create a
filtered view of the ArrayList. Only applications matching the selected status are passed to the
JTable model. Selecting the All option removes the filter and shows every application.

6. Expected Output
When the application runs, the user sees a window with a table listing all saved applications. At
the top there is a filter dropdown and an Add button. Clicking Add opens a dialog with fields for
company, role, date, status, and notes. After submitting, the new entry appears in the table
immediately. The user can select any row to edit it or delete it. Closing the window saves all
data automatically.
Below is a summary of the expected states a user might see in the application:
Scenario What the User Sees
First launch, no data Empty table with a prompt to add the first application
After adding entries Table populated with all applications sorted by date
Filter set to Interview Only applications with Interview status are shown
Clicking a row and editing AddEditDialog opens with the existing data pre-filled
Clicking delete Confirmation dialog appears before the entry is removed
Closing the window Data is saved to file, confirmed by no data loss on next launch
7. Limitations
The following are known limitations of the current version of the application:
• There is no reminder or notification system for follow-up dates
• Data is stored in a local file, not a database, so it is tied to one machine
• There is no option to export data to CSV or any other format
• The application does not connect to the internet or check any job portals
• Only one user profile is supported at a time
8. Conclusion
The Internship Application Tracker is a practical Java project that solves a real problem students
face during placement season. It covers a solid range of core Java concepts including OOP,
enums, collections, file handling, Swing GUI components, and the Stream API, all in one
working application.
The goal was not to build something overly complex but to build something that actually works,
is easy to use, and demonstrates a good understanding of Java fundamentals. The project is
something that any computer science student can genuinely benefit from, which makes it more
than just an academic exercise.
Submitted by: Saakchhi Anand (24BCS10185) and Kadri Rida Shakeel (24BCS12217), Section 611-A
