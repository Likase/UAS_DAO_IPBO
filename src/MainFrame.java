import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame  extends JFrame {
    private final IStudentDAO studentDAO;
    private final ReportGenerator reportGenerator;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    private GradientPanel inputPanel;
    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;

    public MainFrame(IStudentDAO dao, ReportGenerator generator) {
        setTitle("Students Management System");
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        this.studentDAO = dao;
        this.reportGenerator = generator;

        String[] columnNames = {"ID", "Name", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);

        studentTable.setOpaque(false);
        studentTable.getTableHeader().setOpaque(false);

        studentTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color COLOR_1 = new Color(255, 255, 255, 180); // Semi-transparent white
            private final Color COLOR_2 = new Color(240, 240, 240, 180); // Semi-transparent light gray

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Set background for non-selected rows
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? COLOR_1 : COLOR_2);
                    ((JComponent)c).setOpaque(true); // Must be true to paint the color
                } else {
                    // Use default selection colors (which are opaque)
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                    ((JComponent)c).setOpaque(true);
                }
                return c;
            }
        });

        // --- 3. MAKE THE SCROLLPANE TRANSPARENT ---
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.getViewport().setOpaque(false); // Make the viewport transparent
        scrollPane.setOpaque(false); // Make the scroll pane itself transparent

        // --- 4. WRAP SCROLLPANE IN THE IMAGEPANEL ---
        ImagePanel centerPanel = new ImagePanel(new BorderLayout());
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // --- 5. ADD THE IMAGEPANEL TO THE FRAME ---
        add(centerPanel, BorderLayout.CENTER);

        refreshTable();

        inputPanel = new GradientPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        idField = new JTextField(5);
        nameField = new JTextField(15);
        emailField = new JTextField(15);

        JButton addButton = new JButton("Add Student");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton clearButton = new JButton("Clear");

        JLabel idLabel = new JLabel("ID:");
        idLabel.setOpaque(false); // Make transparent
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setOpaque(false); // Make transparent
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setOpaque(false); // Make transparent

        inputPanel.add(idLabel);
        inputPanel.add(idField);
        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(emailLabel);
        inputPanel.add(emailField);

        inputPanel.add(addButton);
        inputPanel.add(updateButton);
        inputPanel.add(deleteButton);
        inputPanel.add(clearButton);

        add(inputPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel();
        JButton reportButton = new JButton("Generate Student Report (PDF)");
        bottomPanel.add(reportButton);

        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText();
            String email = emailField.getText();

            Student student = new Student(id, name, email);
            studentDAO.addStudent(student);

            refreshTable();
        });

        studentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = studentTable.getSelectedRow();
                if (selectedRow != -1) {
                    String id = tableModel.getValueAt(selectedRow, 0).toString();
                    String name = tableModel.getValueAt(selectedRow, 1).toString();
                    String email = tableModel.getValueAt(selectedRow, 2).toString();

                    idField.setText(id);
                    nameField.setText(name);
                    emailField.setText(email);
                    idField.setEditable(false);

                    Color color1 = generateColorFromName(name, 0);
                    Color color2 = generateColorFromName(name, 1);
                    inputPanel.setGradient(color1, color2);
                }
            }
        });

        updateButton.addActionListener(e -> {
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText();
            String email = emailField.getText();

            Student student = new Student(id, name, email);
            studentDAO.updateStudent(student);

            refreshTable();
            idField.setEditable(true);
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student to delete.");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(this, "Are you sure?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                int studentId = (int) tableModel.getValueAt(selectedRow, 0);
                studentDAO.deleteStudent(studentId);
                refreshTable();
            }
        });

        reportButton.addActionListener(e -> {
            JTextField startIdField = new JTextField(5);
            JTextField endIdField = new JTextField(5);

            JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
            panel.add(new JLabel("Start Student ID:"));
            panel.add(startIdField);
            panel.add(new JLabel("End Student ID:"));
            panel.add(endIdField);

            int result = JOptionPane.showConfirmDialog(this, panel,
                    "Enter Student ID Range", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                try {
                    int startId = Integer.parseInt(startIdField.getText());
                    int endId = Integer.parseInt(endIdField.getText());

                    if (endId < startId) {
                        JOptionPane.showMessageDialog(this, "End ID must be greater than Start ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    java.util.Map<String, Object> params = new java.util.HashMap<>();
                    params.put("START_ID", startId);
                    params.put("END_ID", endId);

                    this.reportGenerator.generateStudentListPdf(params);

                    JOptionPane.showMessageDialog(this,
                            "Report 'StudentList.pdf' generated successfully.",
                            "Report Generated",
                            JOptionPane.INFORMATION_MESSAGE);

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter valid numbers for the IDs.", "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this,
                            "Error generating report: " + ex.getMessage(),
                            "Report Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        clearButton.addActionListener(e -> {
            idField.setText("");
            nameField.setText("");
            emailField.setText("");
            idField.setEditable(true);
            studentTable.clearSelection();

            inputPanel.clearGradient();
        });

    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        List<Student> students = studentDAO.getAllStudents();
        for (Student student : students) {
            Object[] row = {
                    student.getStudentId(),
                    student.getName(),
                    student.getEmail()
            };
            tableModel.addRow(row);
        }
    }

    private Color generateColorFromName(String name, int shift) {
        int hash = name.hashCode();
        int r = 180 + (Math.abs(hash >> (shift * 2)) % 75);
        int g = 180 + (Math.abs(hash >> (shift * 4)) % 75);
        int b = 180 + (Math.abs(hash >> (shift * 8)) % 75);
        return new Color(r, g, b);
    }
}
