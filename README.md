# 🍽️ SmartServe – Restaurant Ordering System

A desktop-based restaurant ordering and billing application developed using **Java Swing, JDBC, and MySQL**.

## 📌 Project Overview

SmartServe is designed to simplify restaurant ordering and billing. It allows users to browse available food items, add items to a cart, calculate bills automatically, place orders, and view order history.

## ✨ Features

- Display available food items and prices
- Add food items to the cart
- Select item quantities
- Remove items from the cart
- Automatically calculate the total bill
- Place and save customer orders
- View previous order history
- Dashboard showing total orders and revenue
- Store order information in a MySQL database

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application programming |
| Java Swing | Graphical user interface |
| JDBC | Java–database connectivity |
| MySQL | Database management |
| VS Code | Development environment |

## 🗄️ Database Design

The project uses a MySQL database named `smartserve` with three tables:

1. **menu_items** – Stores food item names, prices, and availability.
2. **orders** – Stores order details, date, total amount, and status.
3. **order_items** – Stores the items and quantities associated with each order.

The database uses primary keys and foreign keys to establish relationships between tables.

## ⚙️ Setup and Installation

### Requirements

- Java JDK 21
- MySQL Server
- MySQL Connector/J
- Visual Studio Code (or another Java IDE)

### Step 1: Clone the Repository

```bash
git clone https://github.com/YOUR-USERNAME/SmartServe.git
```

Replace `YOUR-USERNAME` with your GitHub username.

### Step 2: Create the Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE smartserve;
USE smartserve;

CREATE TABLE menu_items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    item_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'COMPLETED'
);

CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
);

INSERT INTO menu_items (item_name, price) VALUES
('Veg Burger', 80),
('French Fries', 60),
('Veg Pizza', 150),
('Cold Coffee', 70);
```

### Step 3: Configure Database Connection

Open `DBConnection.java` and configure your local MySQL username and password.

**Important:** Use your own local database credentials. Never publish your actual database password on GitHub.

### Step 4: Compile the Application

Open the terminal inside the project folder and execute:

```bash
javac -cp ".;lib/mysql-connector-j-26.10.0.jar" DBConnection.java RestaurantApp.java
```

### Step 5: Run the Application

```bash
java -cp ".;lib/mysql-connector-j-26.10.0.jar" RestaurantApp
```

Make sure MySQL Server is running before starting the application.

## 🎯 Learning Outcomes

This project demonstrates practical implementation of:

- Database connectivity using JDBC
- CRUD operations using SQL
- Primary keys and foreign keys
- Relational database design
- Transactions using commit and rollback
- Java Swing GUI development

## 👨‍💻 Project Information

**Project Name:** SmartServe – Restaurant Ordering System  
**Project Type:** DBMS Mini Project  
**Language:** Java  
**Database:** MySQL

---

*Developed as a college DBMS project.*