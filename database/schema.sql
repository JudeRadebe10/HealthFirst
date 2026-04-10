CREATE DATABASE IF NOT EXISTS HealthFirst;
USE HealthFirst;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CASHIER') NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS suppliers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS medicines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    company VARCHAR(100) NOT NULL,
    supplier_id INT,
    price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 10,
    expiry_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS sales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS sale_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id INT NOT NULL,
    medicine_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_medicine_name ON medicines(name);
CREATE INDEX IF NOT EXISTS idx_expiry_date ON medicines(expiry_date);
CREATE INDEX IF NOT EXISTS idx_sale_date ON sales(sale_date);

-- Insert users. Password for admin is 'admin123', password for cashier is 'cashier123'
INSERT IGNORE INTO users (username, password_hash, role, full_name) VALUES 
('admin', '$2a$10$r/R8zZ3/49oN4v.ZIfD/uuj4k7E0E3n.X7TOWr1.3Tf3900rY0k0K', 'ADMIN', 'System Administrator'),
('cashier', '$2a$10$M9K.pS.M9Gj1Ua2H9P/eGuIq7dEv2VpT4VwFkQ0r/K46V5/UvC5sK', 'CASHIER', 'Jane Doe');

-- Insert suppliers
INSERT IGNORE INTO suppliers (name, contact_person, phone, email, address) VALUES
('PharmaCorp Ltd', 'John Smith', '555-0100', 'john@pharmacorp.com', '123 Pharma Way, Medical District'),
('MediSupply Co.', 'Alice Johnson', '555-0200', 'alice@medisupply.com', '456 Supply Blvd, Industrial Park');

-- Insert medicines
INSERT IGNORE INTO medicines (name, category, company, supplier_id, price, quantity, reorder_level, expiry_date) VALUES
('Paracetamol 500mg', 'Painkiller', 'HealthMakers', 1, 5.99, 100, 20, DATE_ADD(CURDATE(), INTERVAL 365 DAY)),
('Amoxicillin 250mg', 'Antibiotic', 'HealthMakers', 1, 12.50, 50, 10, DATE_ADD(CURDATE(), INTERVAL 180 DAY)),
('Ibuprofen 400mg', 'Painkiller', 'Wellness Inc', 2, 7.99, 15, 20, DATE_ADD(CURDATE(), INTERVAL 15 DAY)),
('Vitamin C 1000mg', 'Supplement', 'Wellness Inc', 2, 9.99, 5, 15, DATE_ADD(CURDATE(), INTERVAL -5 DAY));

-- Insert some dummy sales and items
INSERT IGNORE INTO sales (user_id, sale_date, total_amount) VALUES 
(2, DATE_SUB(NOW(), INTERVAL 2 DAY), 17.98),
(2, DATE_SUB(NOW(), INTERVAL 1 DAY), 12.50);

INSERT IGNORE INTO sale_items (sale_id, medicine_id, quantity, unit_price, subtotal) VALUES
(1, 1, 2, 5.99, 11.98),
(1, 3, 1, 7.99, 7.99),
(2, 2, 1, 12.50, 12.50);
