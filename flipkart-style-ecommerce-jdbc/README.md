# Flipkart-style E-Commerce Store (JDBC)

A learning project inspired by the common online-shopping workflow: browse a catalog, add products to a cart, place an order, update inventory, and review order history. This is not affiliated with or an official Flipkart product.

## Stack
- Java 21
- Maven
- JDBC and MySQL
- Console-based interface

## Features
- Product catalog, product details, stock visibility
- Customer lookup
- Add/remove/view cart and calculate total
- Transactional checkout with stock validation
- Batch insertion of order items
- Inventory decrement and cart clearing in one transaction
- Order history and order-item details
- Custom business exceptions
- Database initialization and non-destructive sample seeding

## Setup in Eclipse
1. Extract the ZIP.
2. Select **File → Import → Maven → Existing Maven Projects** and select this folder.
3. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties`.
4. Fill in your local MySQL credentials. Do not commit `db.properties`.
5. Run `com.kodewala.ecommerce.app.DatabaseSetup`.
6. Run `com.kodewala.ecommerce.app.FlipkartStoreApp`.

Sample accounts: `asha.demo@example.com`, `rahul.demo@example.com`.
Sample products: Wireless Mouse, Laptop Stand, USB-C Cable.

The seeder checks for existing demo emails and product names before inserting. It does not delete or reset existing records.

## Note
This is a JDBC console application, not a production-scale Flipkart clone. It does not include a web/mobile frontend, payment gateway, authentication, shipping, seller portal, or recommendations. Tests are included only as dependencies and have not been run during archive creation.
