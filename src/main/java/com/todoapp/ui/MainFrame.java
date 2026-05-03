package com.todoapp.ui;

import com.todoapp.manager.TaskManager;
import com.todoapp.model.Task;
import com.todoapp.storage.FileStorage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainFrame extends JFrame {

    private static final String FILTER_ALL = "All Tasks";
    private static final String FILTER_ACTIVE = "Active Tasks";
    private static final String FILTER_COMPLETED = "Completed Tasks";

    private final TaskManager taskManager;
    private final TaskTableModel tableModel;
    private final JTable taskTable;
    private final JLabel statusBar;
    private final JComboBox<String> filterCombo;

    public MainFrame() {
        super("ToDo List Manager \u2014 CS-3354");

        taskManager = new TaskManager(new FileStorage());
        tableModel = new TaskTableModel();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(700, 450));
        setLayout(new BorderLayout());

        // ── North: toolbar + filter ──────────────────────────────────────────
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        // Toolbar
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBorder(new EmptyBorder(4, 6, 4, 6));

        JButton newBtn       = makeButton("+ New Task");
        JButton editBtn      = makeButton("Edit Task");
        JButton completeBtn  = makeButton("Mark Completed");
        JButton deleteBtn    = makeButton("Delete Task");
        JButton saveBtn      = makeButton("Save");

        toolBar.add(newBtn);
        toolBar.addSeparator();
        toolBar.add(editBtn);
        toolBar.add(completeBtn);
        toolBar.addSeparator();
        toolBar.add(deleteBtn);
        toolBar.addSeparator();
        toolBar.add(saveBtn);

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setBorder(new EmptyBorder(0, 6, 2, 6));
        filterPanel.add(new JLabel("Show:"));
        filterCombo = new JComboBox<>(new String[]{FILTER_ALL, FILTER_ACTIVE, FILTER_COMPLETED});
        filterCombo.setPreferredSize(new Dimension(160, 26));
        filterPanel.add(filterCombo);

        northPanel.add(toolBar);
        northPanel.add(filterPanel);
        add(northPanel, BorderLayout.NORTH);

        // ── Center: table ────────────────────────────────────────────────────
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setRowHeight(24);
        taskTable.setFillsViewportHeight(true);
        taskTable.getTableHeader().setReorderingAllowed(false);

        // Column widths
        taskTable.getColumnModel().getColumn(0).setPreferredWidth(200); // Title
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Priority
        taskTable.getColumnModel().getColumn(2).setPreferredWidth(90);  // Due Date
        taskTable.getColumnModel().getColumn(3).setPreferredWidth(90);  // Status
        taskTable.getColumnModel().getColumn(4).setPreferredWidth(320); // Description

        // Cell renderers
        taskTable.setDefaultRenderer(Object.class, new TaskRowRenderer());
        taskTable.getColumnModel().getColumn(1).setCellRenderer(new PriorityRenderer());

        add(new JScrollPane(taskTable), BorderLayout.CENTER);

        // ── South: status bar ────────────────────────────────────────────────
        statusBar = new JLabel(" ");
        statusBar.setBorder(new EmptyBorder(4, 10, 4, 10));
        statusBar.setFont(statusBar.getFont().deriveFont(Font.PLAIN, 12f));
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        southPanel.add(statusBar, BorderLayout.WEST);
        add(southPanel, BorderLayout.SOUTH);

        // ── Wire-up events ───────────────────────────────────────────────────
        newBtn.addActionListener(e -> onNewTask());
        editBtn.addActionListener(e -> onEditTask());
        completeBtn.addActionListener(e -> onMarkCompleted());
        deleteBtn.addActionListener(e -> onDeleteTask());
        saveBtn.addActionListener(e -> onSave());

        filterCombo.addActionListener(e -> refreshTable());

        // Double-click opens edit dialog
        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onEditTask();
                }
            }
        });

        // Keyboard shortcuts
        bindKey("ctrl N", e -> onNewTask());
        bindKey("DELETE",  e -> onDeleteTask());
        bindKey("ctrl S",  e -> onSave());

        setLocationRelativeTo(null);
        refreshTable();
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    private void onNewTask() {
        TaskFormDialog dialog = new TaskFormDialog(this, null);
        dialog.setVisible(true);
        Task task = dialog.getTask();
        if (task != null) {
            taskManager.addTask(task);
            refreshTable();
        }
    }

    private void onEditTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            showSelectFirst();
            return;
        }
        Task selected = tableModel.getTaskAt(row);
        // Pass a copy conceptually — dialog modifies fields on the existing object
        TaskFormDialog dialog = new TaskFormDialog(this, selected);
        dialog.setVisible(true);
        Task updated = dialog.getTask();
        if (updated != null) {
            taskManager.updateTask(updated.getId(), updated);
            refreshTable();
        }
    }

    private void onMarkCompleted() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            showSelectFirst();
            return;
        }
        Task selected = tableModel.getTaskAt(row);
        taskManager.markCompleted(selected.getId());
        refreshTable();
    }

    private void onDeleteTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            showSelectFirst();
            return;
        }
        Task selected = tableModel.getTaskAt(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete task \"" + selected.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            taskManager.deleteTask(selected.getId());
            refreshTable();
        }
    }

    private void onSave() {
        taskManager.saveTasks();
        JOptionPane.showMessageDialog(this,
                "Tasks saved successfully.",
                "Saved",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void refreshTable() {
        String filter = (String) filterCombo.getSelectedItem();
        List<Task> displayed;
        if (FILTER_ACTIVE.equals(filter)) {
            displayed = taskManager.getActiveTasks();
        } else if (FILTER_COMPLETED.equals(filter)) {
            displayed = taskManager.getCompletedTasks();
        } else {
            displayed = taskManager.getAllTasks();
        }
        tableModel.setTasks(displayed);
        updateStatusBar();
    }

    private void updateStatusBar() {
        int total = taskManager.getAllTasks().size();
        int completed = taskManager.getCompletedTasks().size();
        statusBar.setText("Total: " + total + "  |  Completed: " + completed
                + "  |  Active: " + (total - completed));
    }

    private void showSelectFirst() {
        JOptionPane.showMessageDialog(this,
                "Please select a task first.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton makeButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(4, 10, 4, 10));
        return btn;
    }

    private void bindKey(String keyStroke, ActionListener action) {
        String name = keyStroke.replace(" ", "_");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyStroke), name);
        getRootPane().getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.actionPerformed(e);
            }
        });
    }

    // ── Cell Renderers ───────────────────────────────────────────────────────

    private class TaskRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            Task task = tableModel.getTaskAt(row);
            if (task.isCompleted()) {
                c.setForeground(isSelected ? Color.LIGHT_GRAY : Color.GRAY);
                Font base = c.getFont();
                // Strikethrough via HTML in the label text
                if (c instanceof JLabel lbl) {
                    String text = value == null ? "" : value.toString();
                    lbl.setText("<html><strike>" + escapeHtml(text) + "</strike></html>");
                }
            } else {
                c.setForeground(isSelected
                        ? table.getSelectionForeground()
                        : table.getForeground());
                if (c instanceof JLabel lbl) {
                    lbl.setText(value == null ? "" : value.toString());
                }
            }
            return c;
        }

        private String escapeHtml(String text) {
            return text.replace("&", "&amp;")
                       .replace("<", "&lt;")
                       .replace(">", "&gt;");
        }
    }

    private class PriorityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            Task task = tableModel.getTaskAt(row);
            if (task.isCompleted()) {
                c.setForeground(isSelected ? Color.LIGHT_GRAY : Color.GRAY);
                return c;
            }

            if (!isSelected) {
                String prio = value == null ? "" : value.toString().toUpperCase();
                c.setForeground(switch (prio) {
                    case "HIGH"   -> new Color(180, 0, 0);
                    case "MEDIUM" -> new Color(180, 100, 0);
                    case "LOW"    -> new Color(0, 130, 0);
                    default       -> table.getForeground();
                });
            } else {
                c.setForeground(table.getSelectionForeground());
            }

            Font bold = c.getFont().deriveFont(Font.BOLD);
            c.setFont(bold);
            return c;
        }
    }
}
