import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;

// Main Student Grade Tracker Application
public class StudentGradeTracker extends JFrame {

    // Store all student records
    private ArrayList<Student> students = new ArrayList<>();

    // GUI components
    private JTextField nameField;
    private JTextField marksField;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    private JLabel totalStudentsLabel;
    private JLabel classAverageLabel;
    private JLabel highestMarkLabel;
    private JLabel lowestMarkLabel;

    // Student class
    static class Student {

        String name;
        ArrayList<Double> marks;

        Student(String name, ArrayList<Double> marks) {
            this.name = name;
            this.marks = marks;
        }

        // Calculate average marks
        double getAverage() {
            double total = 0;

            for (double mark : marks) {
                total += mark;
            }

            return total / marks.size();
        }

        // Find highest mark
        double getHighest() {
            return Collections.max(marks);
        }

        // Find lowest mark
        double getLowest() {
            return Collections.min(marks);
        }

        // Calculate grade
        String getGrade() {
            double average = getAverage();

            if (average >= 90)
                return "A+";
            else if (average >= 80)
                return "A";
            else if (average >= 70)
                return "B";
            else if (average >= 60)
                return "C";
            else if (average >= 50)
                return "D";
            else
                return "F";
        }
    }

    // Constructor
    public StudentGradeTracker() {

        setTitle("Student Grade Tracker");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
                "STUDENT GRADE TRACKER",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(35, 75, 130));
        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 10, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        inputPanel.setBorder(
                BorderFactory.createTitledBorder("Student Details")
        );

        nameField = new JTextField();
        marksField = new JTextField();

        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Marks (comma separated):"));
        inputPanel.add(marksField);

        // Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton addButton = new JButton("Add Student");
        JButton updateButton = new JButton("Update Student");
        JButton deleteButton = new JButton("Delete Student");
        JButton clearButton = new JButton("Clear Fields");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "Name",
                "Marks",
                "Average",
                "Highest",
                "Lowest",
                "Grade"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 13));

        studentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(studentTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Summary panel
        JPanel summaryPanel = new JPanel(
                new GridLayout(2, 2, 15, 10)
        );

        summaryPanel.setBorder(
                BorderFactory.createTitledBorder("Class Summary")
        );

        totalStudentsLabel = new JLabel("Total Students: 0");
        classAverageLabel = new JLabel("Class Average: 0.00");
        highestMarkLabel = new JLabel("Highest Mark: 0.00");
        lowestMarkLabel = new JLabel("Lowest Mark: 0.00");

        summaryPanel.add(totalStudentsLabel);
        summaryPanel.add(classAverageLabel);
        summaryPanel.add(highestMarkLabel);
        summaryPanel.add(lowestMarkLabel);

        mainPanel.add(summaryPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addStudent());

        updateButton.addActionListener(e -> updateStudent());

        deleteButton.addActionListener(e -> deleteStudent());

        clearButton.addActionListener(e -> clearFields());

        // Select a row to view its details
        studentTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int selectedRow = studentTable.getSelectedRow();

                if (selectedRow >= 0) {

                    Student student = students.get(selectedRow);

                    nameField.setText(student.name);
                    marksField.setText(
                            convertMarksToString(student.marks)
                    );
                }
            }
        });

        setVisible(true);
    }

    // Convert comma-separated marks into ArrayList
    private ArrayList<Double> parseMarks(String input) {

        ArrayList<Double> marks = new ArrayList<>();

        try {

            String[] values = input.split(",");

            for (String value : values) {

                double mark = Double.parseDouble(value.trim());

                if (mark < 0 || mark > 100) {
                    throw new IllegalArgumentException(
                            "Marks must be between 0 and 100."
                    );
                }

                marks.add(mark);
            }

            if (marks.isEmpty()) {
                throw new IllegalArgumentException(
                        "Enter at least one mark."
                );
            }

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Enter valid numeric marks separated by commas."
            );
        }

        return marks;
    }

    // Convert marks list into text
    private String convertMarksToString(ArrayList<Double> marks) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < marks.size(); i++) {

            result.append(marks.get(i));

            if (i < marks.size() - 1) {
                result.append(", ");
            }
        }

        return result.toString();
    }

    // Add a student
    private void addStudent() {

        String name = nameField.getText().trim();
        String marksInput = marksField.getText().trim();

        if (name.isEmpty() || marksInput.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter student name and marks."
            );

            return;
        }

        try {

            ArrayList<Double> marks = parseMarks(marksInput);

            Student student = new Student(name, marks);

            students.add(student);

            refreshTable();
            updateSummary();
            clearFields();

            JOptionPane.showMessageDialog(
                    this,
                    "Student added successfully!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Update selected student
    private void updateStudent() {

        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student to update."
            );

            return;
        }

        String name = nameField.getText().trim();
        String marksInput = marksField.getText().trim();

        if (name.isEmpty() || marksInput.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter all details."
            );

            return;
        }

        try {

            ArrayList<Double> marks = parseMarks(marksInput);

            Student student = students.get(selectedRow);

            student.name = name;
            student.marks = marks;

            refreshTable();
            updateSummary();
            clearFields();

            JOptionPane.showMessageDialog(
                    this,
                    "Student updated successfully!"
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Delete selected student
    private void deleteStudent() {

        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student to delete."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            students.remove(selectedRow);

            refreshTable();
            updateSummary();
            clearFields();
        }
    }

    // Refresh student table
    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Student student : students) {

            Object[] row = {

                    student.name,

                    student.marks,

                    String.format("%.2f", student.getAverage()),

                    String.format("%.2f", student.getHighest()),

                    String.format("%.2f", student.getLowest()),

                    student.getGrade()
            };

            tableModel.addRow(row);
        }
    }

    // Update class summary
    private void updateSummary() {

        int totalStudents = students.size();

        double totalMarks = 0;
        int totalSubjects = 0;

        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;

        for (Student student : students) {

            for (double mark : student.marks) {

                totalMarks += mark;
                totalSubjects++;

                if (mark > highest) {
                    highest = mark;
                }

                if (mark < lowest) {
                    lowest = mark;
                }
            }
        }

        double classAverage = 0;

        if (totalSubjects > 0) {
            classAverage = totalMarks / totalSubjects;
        }

        if (totalSubjects == 0) {
            highest = 0;
            lowest = 0;
        }

        totalStudentsLabel.setText(
                "Total Students: " + totalStudents
        );

        classAverageLabel.setText(
                "Class Average: " +
                String.format("%.2f", classAverage)
        );

        highestMarkLabel.setText(
                "Highest Mark: " +
                String.format("%.2f", highest)
        );

        lowestMarkLabel.setText(
                "Lowest Mark: " +
                String.format("%.2f", lowest)
        );
    }

    // Clear input fields
    private void clearFields() {

        nameField.setText("");
        marksField.setText("");

        studentTable.clearSelection();
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StudentGradeTracker();
        });
    }
}