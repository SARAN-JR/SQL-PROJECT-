CREATE DATABASE IF NOT EXISTS supermarketdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE supermarketdb;

CREATE TABLE IF NOT EXISTS category (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS supplier (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(150) NOT NULL,
    street VARCHAR(150),
    city VARCHAR(100),
    state VARCHAR(100),
    pin_code CHAR(6),
    price DECIMAL(10,2)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS supplier_phone (
    supplier_id INT NOT NULL,
    phone CHAR(10) NOT NULL,
    PRIMARY KEY (supplier_id, phone),
    CONSTRAINT fk_supplier_phone_supplier FOREIGN KEY (supplier_id)
        REFERENCES supplier(supplier_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employee (
    employee_id INT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    salary DECIMAL(10,2),
    `role` VARCHAR(80) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employee_phone (
    employee_id INT NOT NULL,
    phone CHAR(10) NOT NULL,
    PRIMARY KEY (employee_id, phone),
    CONSTRAINT fk_employee_phone_employee FOREIGN KEY (employee_id)
        REFERENCES employee(employee_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer (
    customer_id INT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    street VARCHAR(150),
    city VARCHAR(100),
    state VARCHAR(100),
    pin_code CHAR(6),
    email VARCHAR(254)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer_phone (
    customer_id INT NOT NULL,
    phone CHAR(10) NOT NULL,
    PRIMARY KEY (customer_id, phone),
    CONSTRAINT fk_customer_phone_customer FOREIGN KEY (customer_id)
        REFERENCES customer(customer_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS product (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    category_id INT NOT NULL,
    expiry_date DATE,
    CONSTRAINT chk_product_quantity CHECK (quantity >= 0),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id)
        REFERENCES category(category_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS product_supplier (
    product_id INT NOT NULL,
    supplier_id INT NOT NULL,
    PRIMARY KEY (product_id, supplier_id),
    CONSTRAINT fk_product_supplier_product FOREIGN KEY (product_id)
        REFERENCES product(product_id) ON DELETE CASCADE,
    CONSTRAINT fk_product_supplier_supplier FOREIGN KEY (supplier_id)
        REFERENCES supplier(supplier_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bill (
    bill_id INT PRIMARY KEY,
    bill_date DATE NOT NULL,
    customer_id INT NOT NULL,
    employee_id INT NOT NULL,
    CONSTRAINT fk_bill_customer FOREIGN KEY (customer_id)
        REFERENCES customer(customer_id) ON DELETE RESTRICT,
    CONSTRAINT fk_bill_employee FOREIGN KEY (employee_id)
        REFERENCES employee(employee_id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS product_bill (
    bill_id INT NOT NULL,
    product_id INT NOT NULL,
    supplier_id INT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(12,2) GENERATED ALWAYS AS (quantity * unit_price) STORED,
    PRIMARY KEY (bill_id, product_id),
    CONSTRAINT chk_product_bill_quantity CHECK (quantity > 0),
    CONSTRAINT fk_product_bill_bill FOREIGN KEY (bill_id)
        REFERENCES bill(bill_id) ON DELETE CASCADE,
    CONSTRAINT fk_product_bill_product FOREIGN KEY (product_id)
        REFERENCES product(product_id) ON DELETE RESTRICT,
    CONSTRAINT fk_product_bill_supplier FOREIGN KEY (supplier_id)
        REFERENCES supplier(supplier_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payment (
    payment_id INT PRIMARY KEY,
    bill_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(10) NOT NULL,
    payment_date DATE NOT NULL,
    CONSTRAINT chk_payment_amount CHECK (amount > 0),
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('Cash', 'Card', 'UPI')),
    CONSTRAINT fk_payment_bill FOREIGN KEY (bill_id)
        REFERENCES bill(bill_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW v_bill_total AS
SELECT b.bill_id, b.bill_date, COALESCE(SUM(pb.subtotal), 0.00) AS total_amount
FROM bill b
LEFT JOIN product_bill pb ON pb.bill_id = b.bill_id
GROUP BY b.bill_id, b.bill_date;
