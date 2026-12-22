USE supermarketdb;

INSERT INTO category (category_id, category_name) VALUES
(1, 'Staples'),
(2, 'Dairy'),
(3, 'Beverages'),
(4, 'Personal Care'),
(5, 'Snacks');

INSERT INTO supplier (supplier_id, supplier_name, street, city, state, pin_code, price) VALUES
(1, 'Kaveri Wholesale Traders', 'NSR Road', 'Coimbatore', 'Tamil Nadu', '641011', 1250.00),
(2, 'Delta Farm Supplies', 'Thanjavur Main Road', 'Thanjavur', 'Tamil Nadu', '613001', 890.50),
(3, 'Chennai Fresh Distributors', 'Mint Street', 'Chennai', 'Tamil Nadu', '600001', 1560.00),
(4, 'Kongu Dairy Products', 'Perundurai Road', 'Erode', 'Tamil Nadu', '638011', 720.00),
(5, 'Madurai General Agencies', 'West Masi Street', 'Madurai', 'Tamil Nadu', '625001', 980.00);

INSERT INTO supplier_phone (supplier_id, phone) VALUES
(1, '9843012345'), (2, '9840512345'), (3, '9884012345'),
(4, '9443012345'), (5, '9842112345');

INSERT INTO employee (employee_id, first_name, last_name, salary, `role`) VALUES
(1, 'Arun', 'Kumar', 28000.00, 'Manager'),
(2, 'Meena', 'Lakshmi', 22000.00, 'Cashier'),
(3, 'Karthik', 'Rajan', 21000.00, 'Cashier'),
(4, 'Priya', 'Devi', 24000.00, 'Inventory Clerk');

INSERT INTO employee_phone (employee_id, phone) VALUES
(1, '9840011122'), (2, '9840011123'), (3, '9840011124'), (4, '9840011125');

INSERT INTO customer (customer_id, first_name, last_name, street, city, state, pin_code, email) VALUES
(1, 'Suresh', 'Babu', 'Avinashi Road', 'Coimbatore', 'Tamil Nadu', '641018', 'suresh.babu@example.com'),
(2, 'Anitha', 'Ravi', 'Anna Nagar', 'Chennai', 'Tamil Nadu', '600040', 'anitha.ravi@example.com'),
(3, 'Vignesh', 'M', 'KK Nagar', 'Madurai', 'Tamil Nadu', '625020', 'vignesh.m@example.com'),
(4, 'Deepa', 'Kannan', 'Gandhi Road', 'Erode', 'Tamil Nadu', '638001', 'deepa.kannan@example.com'),
(5, 'Naveen', 'Raj', 'Thillai Nagar', 'Tiruchirappalli', 'Tamil Nadu', '620018', 'naveen.raj@example.com');

INSERT INTO customer_phone (customer_id, phone) VALUES
(1, '9842210101'), (2, '9840010202'), (3, '9443010303'),
(4, '9843010404'), (5, '9842410505');

INSERT INTO product (product_id, product_name, quantity, category_id, expiry_date) VALUES
(1, 'Ponni Rice 5 kg', 60, 1, '2027-10-31'),
(2, 'Toor Dal 1 kg', 45, 1, '2027-08-15'),
(3, 'Aavin Toned Milk 1 L', 30, 2, '2026-12-20'),
(4, 'Farm Fresh Curd 500 g', 25, 2, '2026-12-18'),
(5, 'Filter Coffee 500 g', 40, 3, '2027-06-30'),
(6, 'Tender Coconut Water 1 L', 22, 3, '2027-01-31'),
(7, 'Herbal Bath Soap 125 g', 50, 4, '2028-03-31'),
(8, 'Neem Shampoo 180 ml', 28, 4, '2028-01-31'),
(9, 'Murukku 200 g', 35, 5, '2027-02-28'),
(10, 'Banana Chips 150 g', 32, 5, '2027-03-31');

INSERT INTO product_supplier (product_id, supplier_id) VALUES
(1, 1), (2, 2), (3, 4), (4, 4), (5, 3),
(6, 3), (7, 5), (8, 5), (9, 2), (10, 1);

INSERT INTO bill (bill_id, bill_date, customer_id, employee_id) VALUES
(1, '2026-12-01', 1, 2),
(2, '2026-12-02', 2, 3),
(3, '2026-12-03', 3, 2),
(4, '2026-12-04', 4, 3),
(5, '2026-12-05', 5, 2),
(6, '2026-12-06', 1, 1);

INSERT INTO product_bill (bill_id, product_id, supplier_id, quantity, unit_price) VALUES
(1, 1, 1, 1, 425.00),
(1, 3, 4, 2, 36.00),
(2, 2, 2, 1, 145.00),
(2, 5, 3, 1, 220.00),
(3, 7, 5, 2, 48.00),
(3, 9, 2, 1, 65.00),
(4, 4, 4, 2, 32.00),
(4, 10, 1, 1, 85.00),
(5, 6, 3, 1, 110.00),
(5, 8, 5, 1, 165.00),
(6, 1, 1, 1, 425.00),
(6, 2, 2, 2, 145.00);

INSERT INTO payment (payment_id, bill_id, amount, payment_method, payment_date) VALUES
(1, 1, 497.00, 'UPI', '2026-12-01'),
(2, 2, 365.00, 'Cash', '2026-12-02'),
(3, 3, 161.00, 'Card', '2026-12-03'),
(4, 4, 149.00, 'UPI', '2026-12-04'),
(5, 5, 275.00, 'Cash', '2026-12-05'),
(6, 6, 715.00, 'Card', '2026-12-06');
