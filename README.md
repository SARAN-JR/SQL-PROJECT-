# Supermarket Management System

A Java 17 Swing desktop CRUD application using JDBC and MySQL 8. The project includes a 12-table schema, Tamil Nadu sample records, and the `v_bill_total` view.

## Requirements

- JDK 17 (the JDK installation must provide both `java` and `javac`)
- MySQL Server 8.x
- MySQL Connector/J 8.x JAR

## Database setup

1. Start MySQL Server and open PowerShell in this project folder.
2. Run the schema script:

   ```powershell
   mysql -u root -p < schema.sql
   ```

3. Load the sample data:

   ```powershell
   mysql -u root -p supermarketdb < data.sql
   ```

The scripts expect a fresh `supermarketdb`. If you already created these tables or loaded the sample data, reset only this project database before rerunning:

```sql
DROP DATABASE supermarketdb;
```

Then run both commands above again. `schema.sql` does not delete existing tables.

## Configure and run

1. Open `src\main\java\supermarket\DBConnection.java`.
2. Set `USER` and `PASSWORD` to a MySQL account that can access `supermarketdb`. The default JDBC URL is `jdbc:mysql://localhost:3306/supermarketdb`.
3. Download MySQL Connector/J from the official MySQL download page and note the full JAR path. For example, `C:\mysql\mysql-connector-j-8.4.0.jar`.
4. From the project root, compile and run:

   ```powershell
   New-Item -ItemType Directory -Force out
   javac -cp ".;C:\mysql\mysql-connector-j-8.4.0.jar" -d out src\main\java\supermarket\*.java
   java -cp "out;C:\mysql\mysql-connector-j-8.4.0.jar" supermarket.Main
   ```

Replace the example JAR path with the actual downloaded file. Keep the quotes around the classpaths. The application opens with one tab per database table; refresh a tab to retry loading if MySQL was unavailable when the application started.

## Screenshot script

Run the application after loading `data.sql`. The form fields appear in the order listed. Use the tab titles exactly as written. Take a screenshot of the full application for each letter.

1. **a — Main window with all tabs:** Launch the application and take a screenshot showing the tab strip. Resize/maximize the window if necessary to show all 12 tab titles.
2. **b — Product form and grid:** Click **Product**. Click the row for product ID `1` so its values fill the form and the populated product grid remains visible.
3. **c — Customer form and grid:** Click **Customer**. Click customer ID `1` to fill the form and show the customer grid.
4. **d — Bill Items subtotal and Bill tab:** Click **Bill Items** and show the grid columns `bill_id`, `product_id`, `supplier_id`, `quantity`, `unit_price`, and generated `subtotal`. Take the screenshot. Then click **Bill** and take a second screenshot showing bill records. This step produces two screenshots.
5. **e — Payment form and grid:** Click **Payment**. Click payment ID `1` to fill the form and show the payment grid.
6. **f — Validation message:** Click **Customer**. Clear the form, enter Customer ID `99`, First Name `Test`, and Email `not-an-email`; leave other optional fields blank. Click **Add** and capture the validation dialog. Dismiss it with **OK**; no row was inserted.
7. **g — Database error message:** To show the requested duplicate-key example, click **Category**, enter Category ID `1` and Category Name `Duplicate test`, then click **Add** and capture “A record with this key already exists.” Dismiss with **OK**. Alternatively, click **Product**, enter Product ID `99`, Product Name `Missing category test`, Quantity `1`, Category ID `999`, and leave Expiry Date blank; click **Add** and capture “The related record does not exist.” Dismiss with **OK**. Neither failed insert is saved.
8. **h — Add success message:** Click **Category**, enter Category ID `6` and Category Name `Organic`, click **Add**, and capture “Record added.” Dismiss with **OK**. The new category appears in the grid.

For a phone/PIN validation screenshot instead of the invalid email: use **Customer Phone** with Customer ID `1` and Phone `12345`, or use **Customer** with a six-character nonnumeric/short PIN such as `123` and all required fields valid.
