package supermarket;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.Dimension;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShow);
    }

    private static void createAndShow() {
        JFrame frame = new JFrame("Supermarket Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JTabbedPane tabs = new JTabbedPane();

        addTab(tabs, "Category", "category",
                f("Category ID", "category_id", Field.Type.INT, true, true),
                f("Category Name", "category_name", Field.Type.TEXT, true, false));
        addTab(tabs, "Product", "product",
                f("Product ID", "product_id", Field.Type.INT, true, true),
                f("Product Name", "product_name", Field.Type.TEXT, true, false),
                f("Quantity", "quantity", Field.Type.INT, true, false),
                f("Category ID", "category_id", Field.Type.INT, true, false),
                f("Expiry Date", "expiry_date", Field.Type.DATE, false, false));
        addTab(tabs, "Customer", "customer",
                f("Customer ID", "customer_id", Field.Type.INT, true, true),
                f("First Name", "first_name", Field.Type.TEXT, true, false),
                f("Last Name", "last_name", Field.Type.TEXT, false, false),
                f("Street", "street", Field.Type.TEXT, false, false),
                f("City", "city", Field.Type.TEXT, false, false),
                f("State", "state", Field.Type.TEXT, false, false),
                f("PIN Code", "pin_code", Field.Type.PIN, false, false),
                f("Email", "email", Field.Type.EMAIL, false, false));
        addTab(tabs, "Customer Phone", "customer_phone",
                f("Customer ID", "customer_id", Field.Type.INT, true, true),
                f("Phone", "phone", Field.Type.PHONE, true, true));
        addTab(tabs, "Supplier", "supplier",
                f("Supplier ID", "supplier_id", Field.Type.INT, true, true),
                f("Supplier Name", "supplier_name", Field.Type.TEXT, true, false),
                f("Street", "street", Field.Type.TEXT, false, false),
                f("City", "city", Field.Type.TEXT, false, false),
                f("State", "state", Field.Type.TEXT, false, false),
                f("PIN Code", "pin_code", Field.Type.PIN, false, false),
                f("Price", "price", Field.Type.DECIMAL, false, false));
        addTab(tabs, "Supplier Phone", "supplier_phone",
                f("Supplier ID", "supplier_id", Field.Type.INT, true, true),
                f("Phone", "phone", Field.Type.PHONE, true, true));
        addTab(tabs, "Product Supplier", "product_supplier",
                f("Product ID", "product_id", Field.Type.INT, true, true),
                f("Supplier ID", "supplier_id", Field.Type.INT, true, true));
        addTab(tabs, "Employee", "employee",
                f("Employee ID", "employee_id", Field.Type.INT, true, true),
                f("First Name", "first_name", Field.Type.TEXT, true, false),
                f("Last Name", "last_name", Field.Type.TEXT, false, false),
                f("Salary", "salary", Field.Type.DECIMAL, false, false),
                f("Role", "role", Field.Type.TEXT, true, false));
        addTab(tabs, "Employee Phone", "employee_phone",
                f("Employee ID", "employee_id", Field.Type.INT, true, true),
                f("Phone", "phone", Field.Type.PHONE, true, true));
        addTab(tabs, "Bill", "bill",
                f("Bill ID", "bill_id", Field.Type.INT, true, true),
                f("Bill Date", "bill_date", Field.Type.DATE, true, false),
                f("Customer ID", "customer_id", Field.Type.INT, true, false),
                f("Employee ID", "employee_id", Field.Type.INT, true, false));
        addTab(tabs, "Bill Items", "product_bill",
                f("Bill ID", "bill_id", Field.Type.INT, true, true),
                f("Product ID", "product_id", Field.Type.INT, true, true),
                f("Supplier ID", "supplier_id", Field.Type.INT, false, false),
                f("Quantity", "quantity", Field.Type.INT, true, false),
                f("Unit Price", "unit_price", Field.Type.DECIMAL, true, false));
        addTab(tabs, "Payment", "payment",
                f("Payment ID", "payment_id", Field.Type.INT, true, true),
                f("Bill ID", "bill_id", Field.Type.INT, true, false),
                f("Amount", "amount", Field.Type.DECIMAL, true, false),
                f("Payment Method (Cash/Card/UPI)", "payment_method", Field.Type.TEXT, true, false),
                f("Payment Date", "payment_date", Field.Type.DATE, true, false));

        frame.setContentPane(tabs);
        frame.setPreferredSize(new Dimension(1120, 720));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void addTab(JTabbedPane tabs, String title, String table, Field... fields) {
        tabs.addTab(title, new BasePanel(table, fields));
    }

    private static Field f(String label, String column, Field.Type type, boolean required, boolean key) {
        return new Field(label, column, type, required, key);
    }
}
