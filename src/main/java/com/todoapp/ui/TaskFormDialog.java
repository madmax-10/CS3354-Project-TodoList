package com.todoapp.ui;

import com.todoapp.model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class TaskFormDialog extends JDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final String DATE_EMPTY = "  /  /    ";

    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JFormattedTextField dueDateField;
    private final JComboBox<String> priorityCombo;

    private Task resultTask;
    private final Task existingTask;

    public TaskFormDialog(Frame owner, Task taskToEdit) {
        super(owner, taskToEdit == null ? "New Task" : "Edit Task", true);
        this.existingTask = taskToEdit;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(450, 340);
        setResizable(false);
        setLocationRelativeTo(owner);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(new EmptyBorder(16, 16, 8, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        contentPanel.add(new JLabel("Title: *"), gbc);
        titleField = new JTextField(28);
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(titleField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        contentPanel.add(new JLabel("Description:"), gbc);
        descriptionArea = new JTextArea(3, 28);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.CENTER;
        contentPanel.add(descScroll, gbc);

        // Due Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel dueDateLabel = new JLabel("Due Date (MM/DD/YYYY):");
        contentPanel.add(dueDateLabel, gbc);
        dueDateField = createDateField();
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(dueDateField, gbc);

        // Priority
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        contentPanel.add(new JLabel("Priority:"), gbc);
        priorityCombo = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH"});
        gbc.gridx = 1; gbc.weightx = 1.0;
        contentPanel.add(priorityCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        setLayout(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Pre-populate when editing
        if (taskToEdit != null) {
            titleField.setText(taskToEdit.getTitle());
            descriptionArea.setText(taskToEdit.getDescription());
            String savedDate = taskToEdit.getDueDate();
            if (savedDate != null && !savedDate.isEmpty()) {
                dueDateField.setText(savedDate);
            }
            String prio = taskToEdit.getPriority().toUpperCase();
            priorityCombo.setSelectedItem(prio);
        }

        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> dispose());

        // Allow Enter to save from title field
        titleField.addActionListener(e -> onSave());

        // ESC closes dialog
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        getRootPane().setDefaultButton(saveButton);
    }

    private void onSave() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Title is required.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            titleField.requestFocusInWindow();
            return;
        }

        String description = descriptionArea.getText().trim();
        String dueDate = dueDateField.getText().trim();
        if (dueDate.equals(DATE_EMPTY.trim()) || dueDate.isEmpty()) {
            dueDate = "";
        } else {
            // Validate that the entered date is a real calendar date
            try {
                LocalDate.parse(dueDate, DATE_FMT);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Due date is not a valid date.\nPlease use MM/DD/YYYY (e.g. 05/31/2026).",
                        "Invalid Date",
                        JOptionPane.ERROR_MESSAGE);
                dueDateField.requestFocusInWindow();
                return;
            }
        }
        String priority = (String) priorityCombo.getSelectedItem();

        if (existingTask != null) {
            existingTask.setTitle(title);
            existingTask.setDescription(description);
            existingTask.setDueDate(dueDate);
            existingTask.setPriority(priority);
            resultTask = existingTask;
        } else {
            resultTask = new Task(title, description, dueDate, priority);
        }
        dispose();
    }

    private JFormattedTextField createDateField() {
        try {
            MaskFormatter mask = new MaskFormatter("##/##/####");
            mask.setPlaceholderCharacter(' ');
            mask.setValidCharacters("0123456789");
            JFormattedTextField field = new JFormattedTextField(mask);
            field.setColumns(12);
            field.setFocusLostBehavior(JFormattedTextField.PERSIST);
            field.setFont(new Font(Font.MONOSPACED, Font.PLAIN, field.getFont().getSize()));
            return field;
        } catch (ParseException e) {
            return new JFormattedTextField();
        }
    }

    public Task getTask() {
        return resultTask;
    }
}
