package supermarket;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

public final class BasePanel extends JPanel {
    private final String table;
    private final Field[] fields;
    private final Map<Field, JTextField> inputs = new LinkedHashMap<>();
    private final JTable grid = new JTable();
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JLabel status = new JLabel(" ");
    private Map<String, Object> selectedKeys;

    public BasePanel(String table, Field[] fields) {
        this.table = table;
        this.fields = fields.clone();
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel north = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Record details"));
        for (Field field : this.fields) {
            form.add(new JLabel(field.getLabel() + (field.isRequired() ? " *" : "")));
            JTextField input = new JTextField(16);
            inputs.put(field, input);
            form.add(input);
        }
        north.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton addButton = new JButton("Add");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(refreshButton);
        north.add(buttons, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.setAutoCreateRowSorter(true);
        add(new JScrollPane(grid), BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        add(status, BorderLayout.SOUTH);

        addButton.addActionListener(event -> addRecord());
        updateButton.addActionListener(event -> updateRecord());
        deleteButton.addActionListener(event -> deleteRecord());
        clearButton.addActionListener(event -> clearForm());
        refreshButton.addActionListener(event -> loadRows(true));
        grid.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        loadRows(false);
    }

    private void addRecord() {
        Object[] values = readAndValidate();
        if (values == null) {
            return;
        }
        StringBuilder sql = new StringBuilder("INSERT INTO `").append(table).append("` (");
        appendColumns(sql, fields, false, false);
        sql.append(") VALUES (");
        appendPlaceholders(sql, fields.length);
        sql.append(')');

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindValues(statement, values);
            statement.executeUpdate();
            showMessage("Record added.");
            clearForm();
            loadRows(false);
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private void updateRecord() {
        if (selectedKeys == null) {
            return;
        }
        List<Field> editableFields = nonKeyFields();
        if (editableFields.isEmpty()) {
            return;
        }
        Object[] values = readAndValidate();
        if (values == null) {
            return;
        }

        StringBuilder sql = new StringBuilder("UPDATE `").append(table).append("` SET ");
        for (int i = 0; i < editableFields.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append('`').append(editableFields.get(i).getColumn()).append("` = ?");
        }
        appendWhereKeys(sql);

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int parameter = 1;
            for (int i = 0; i < fields.length; i++) {
                if (!fields[i].isKey()) {
                    statement.setObject(parameter++, values[i]);
                }
            }
            bindSelectedKeys(statement, parameter);
            statement.executeUpdate();
            showMessage("Record updated.");
            clearForm();
            loadRows(false);
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private void deleteRecord() {
        if (selectedKeys == null) {
            return;
        }
        StringBuilder sql = new StringBuilder("DELETE FROM `").append(table).append('`');
        appendWhereKeys(sql);
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bindSelectedKeys(statement, 1);
            statement.executeUpdate();
            showMessage("Record deleted.");
            clearForm();
            loadRows(false);
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private Object[] readAndValidate() {
        Object[] values = new Object[fields.length];
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            String value = inputs.get(field).getText();
            String error = field.validate(value);
            if (error != null) {
                showMessage(error);
                inputs.get(field).requestFocusInWindow();
                return null;
            }
            values[i] = field.toDatabaseValue(value);
        }
        return values;
    }

    private void loadRows(boolean reportDialog) {
        status.setText(" ");
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM `" + table + "`");
             ResultSet result = statement.executeQuery()) {
            Vector<String> columns = new Vector<>();
            int columnCount = result.getMetaData().getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                columns.add(result.getMetaData().getColumnLabel(i));
            }
            Vector<Vector<Object>> rows = new Vector<>();
            while (result.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(result.getObject(i));
                }
                rows.add(row);
            }
            grid.setModel(new DefaultTableModel(rows, columns) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            });
        } catch (SQLException ex) {
            status.setText("Could not load " + table + ": " + ex.getMessage());
            if (reportDialog) {
                showSqlError(ex);
            }
        }
    }

    private void fillFormFromSelection() {
        int viewRow = grid.getSelectedRow();
        if (viewRow < 0) {
            selectedKeys = null;
            updateButton.setEnabled(false);
            deleteButton.setEnabled(false);
            return;
        }
        int row = grid.convertRowIndexToModel(viewRow);
        selectedKeys = new LinkedHashMap<>();
        for (int column = 0; column < grid.getColumnCount(); column++) {
            String name = grid.getColumnName(column);
            for (Field field : fields) {
                if (field.getColumn().equals(name)) {
                    Object value = grid.getModel().getValueAt(row, column);
                    inputs.get(field).setText(value == null ? "" : value.toString());
                    if (field.isKey()) {
                        selectedKeys.put(field.getColumn(), value);
                    }
                    break;
                }
            }
        }
        updateButton.setEnabled(!nonKeyFields().isEmpty());
        deleteButton.setEnabled(true);
    }

    private void clearForm() {
        grid.clearSelection();
        selectedKeys = null;
        for (JTextField input : inputs.values()) {
            input.setText("");
        }
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private List<Field> nonKeyFields() {
        List<Field> result = new ArrayList<>();
        for (Field field : fields) {
            if (!field.isKey()) {
                result.add(field);
            }
        }
        return result;
    }

    private void appendWhereKeys(StringBuilder sql) {
        boolean first = true;
        for (Field field : fields) {
            if (field.isKey()) {
                sql.append(first ? " WHERE " : " AND ");
                sql.append('`').append(field.getColumn()).append("` = ?");
                first = false;
            }
        }
    }

    private void bindSelectedKeys(PreparedStatement statement, int start) throws SQLException {
        int parameter = start;
        for (Field field : fields) {
            if (field.isKey()) {
                statement.setObject(parameter++, selectedKeys.get(field.getColumn()));
            }
        }
    }

    private static void appendColumns(StringBuilder sql, Field[] fields, boolean keysOnly, boolean nonKeysOnly) {
        boolean first = true;
        for (Field field : fields) {
            if ((keysOnly && !field.isKey()) || (nonKeysOnly && field.isKey())) {
                continue;
            }
            if (!first) {
                sql.append(", ");
            }
            sql.append('`').append(field.getColumn()).append('`');
            first = false;
        }
    }

    private static void appendPlaceholders(StringBuilder sql, int count) {
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append('?');
        }
    }

    private static void bindValues(PreparedStatement statement, Object[] values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
    }

    private void showSqlError(SQLException ex) {
        String message;
        switch (ex.getErrorCode()) {
            case 1062:
                message = "A record with this key already exists.";
                break;
            case 1452:
                message = "The related record does not exist.";
                break;
            case 1451:
                message = "Other records depend on this one, so it cannot be deleted.";
                break;
            case 3819:
                message = "A value breaks a table rule.";
                break;
            default:
                message = "Database error: " + ex.getMessage();
        }
        showMessage(message);
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Supermarket Management System",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
