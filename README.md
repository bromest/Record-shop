# The Record Shop — E-Commerce API & Storefront

Full-stack e-commerce record store built with a **Spring Boot 4 / Java 17** REST API, **JWT** authentication, and **MySQL**, paired with a custom vinyl-inspired **HTML/CSS/JS** storefront served directly from Spring Boot.

---

## Features

### Backend API
- **Authentication & Authorization (`JWT`):** Register, login, and role-based access control (`ROLE_USER` / `ROLE_ADMIN`). Public sign-ups always receive `ROLE_USER`; only an authenticated admin token can assign `ADMIN` on `POST /register`.
- **Categories & Products:** Public catalog browsing and multi-filter search (`cat`, `minPrice`, `maxPrice`, `subCategory`), plus admin-only CRUD endpoints.
- **Shopping Cart:** Persistent per-user cart with add, quantity update, clear, and server-side **stock-limit enforcement** (`400 Bad Request` if adding/updating past available stock).
- **User Profile & Account Deletion:** Load/save/update shipping info and permanent **full-account cascade delete** (`order_line_items` → `orders` → `shopping_cart` → `profiles` → `users`) inside a transaction.
- **Transactional Checkout & Live Stock:** `POST /orders` validates and decrements product stock, creates order line items, and clears the cart atomically. Canceling/deleting an order (`DELETE /orders/{orderId}`) restores product stock and enforces ownership (`403 Forbidden` for other users' orders).
- **Javadoc Standard:** Consistent Javadoc documentation (`/** ... */`) across controllers, services, models, repositories, security classes, and unit tests.

### Storefront UI
- **Vinyl Charcoal (`#1E1D1A`) Theme:** Subtle pure-CSS concentric LP grooves backdrop, crisp album-sleeve cards, cobalt active navigation underline, and custom inline-SVG empty states for Cart and Orders.
- **Category-Aware Disc Hover Peek:** Vinyl records reveal a black LP, CDs reveal a silver reflective disc, and music accessories stay flat.
- **Staff Pick Audio Preview:** `Mulatu Astatke — Éthiopiques Vol. 4 (CD)` hero strip with 30-second iTunes preview streams synced to the spinning CD and progress bar.
- **Upgraded Filter Crate:** Live search bar, category tabs, sort selector (`Staff order`, `Price: Low to high`, `Price: High to low`), price sliders (`$0–$2,000`), quick price preset pills, `Featured / Staff picks only`, `In stock only`, dynamic `Genre` / `Finish / Color` label, and active filter count badge.
- **Live Cart & Order Viewer:** Disabled `+` button at max stock (`Max stock (X)`), confirmation prompt before canceling an order, clean `Order placed` cards, and auto-dismissing item-specific toast notifications.
- **Auth-Aware Controls:** Logged-out users see `Sign in to add — $16.99` on the Staff Pick and are prompted with the login modal instead of hitting a `401` error.

---

## System Architecture

![The Record Shop System Design and Architecture](docs/architecture.svg)

---

## Tech Stack

- **Backend:** Java 17, Spring Boot 4.0.2, Spring Data JPA, Hibernate, Spring Security, JWT (`jjwt`)
- **Database:** MySQL (`recordshop`)
- **Testing:** JUnit 5, Mockito, H2 (in-memory for repository tests)
- **API Docs:** OpenAPI / Swagger UI (`/swagger-ui.html`)
- **Frontend:** HTML5, CSS3, Bootstrap 5, Vanilla JavaScript, Axios, Mustache.js

---

## Getting Started

### Prerequisites
- **Java 17** (e.g., Amazon Corretto 17)
- **MySQL 8+** running locally on port `3306`
- **Maven** (or the included `./mvnw` wrapper) / IntelliJ IDEA

### 1. Set up the database
Run the SQL script in MySQL Workbench (or the MySQL CLI):
```text
database/create_database_recordshop.sql
```
This creates the `recordshop` schema and seeds categories, vinyl records (including **Mulatu Astatke**), CDs (including **Éthiopiques Vol. 4** and **Tewodros Tadesse — Zimita**), music accessories, and starter accounts.

### 2. Configure database credentials (optional)
`src/main/resources/application.properties` supports environment variables with local defaults:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/${DB_NAME:recordshop}
spring.datasource.username=${DB_USERNAME:username}
spring.datasource.password=${DB_PASSWORD:password}
```

### 3. Run the application
From IntelliJ IDEA, run `org.yearup.ECommerceApplication`, or from the command line:
```bash
./mvnw spring-boot:run
```
- **Storefront:** `http://localhost:8080/capstone-client-recordshop/index.html`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

### 4. Run the unit tests
```bash
./mvnw test
```
Current suite: **16/16 passing** across 5 test classes:
- `ProductServiceTest` (3 tests — Bug 1 search fix, combined filters, Bug 2 stock update fix)
- `ProductRepositoryTest` (1 test — JPA repository mapping with H2)
- `AuthenticationControllerTest` (3 tests — admin-only role assignment on `/register`)
- `ShoppingCartServiceTest` (4 tests — stock-limit guards, 404 handling, delete on `0`)
- `OrderServiceTest` (5 tests — checkout stock decrement, insufficient stock, empty cart, restock on delete, 403 ownership check)

---

## API Endpoints

| Area | Method | Endpoint | Access | Description |
|------|--------|----------|--------|-------------|
| Auth | `POST` | `/register` | Public (Admin for `role`) | Register a new account (creates empty profile) |
| Auth | `POST` | `/login` | Public | Authenticate and receive JWT token |
| Categories | `GET` | `/categories` | Public | List all categories |
| Categories | `GET` | `/categories/{id}` | Public | Get category by ID |
| Categories | `GET` | `/categories/{categoryId}/products` | Public | List products in a category |
| Categories | `POST` | `/categories` | Admin | Create category |
| Categories | `PUT` | `/categories/{id}` | Admin | Update category |
| Categories | `DELETE` | `/categories/{id}` | Admin | Delete category |
| Products | `GET` | `/products` | Public | Search products (`cat`, `minPrice`, `maxPrice`, `subCategory`) |
| Products | `GET` | `/products/{id}` | Public | Get product by ID |
| Products | `POST` | `/products` | Admin | Create product |
| Products | `PUT` | `/products/{id}` | Admin | Update product (including `stock`) |
| Products | `DELETE` | `/products/{id}` | Admin | Delete product |
| Cart | `GET` | `/cart` | Authenticated | Get current user's cart |
| Cart | `POST` | `/cart/products/{productId}` | Authenticated | Add item (or increment, capped at stock) |
| Cart | `PUT` | `/cart/products/{productId}` | Authenticated | Update quantity (capped at stock; `<= 0` removes) |
| Cart | `DELETE` | `/cart` | Authenticated | Clear cart |
| Profile | `GET` | `/profile` | Authenticated | Get current user's profile |
| Profile | `PUT` | `/profile` | Authenticated | Save or update profile |
| Profile | `DELETE` | `/profile` | Authenticated | Permanently delete account and related rows |
| Orders | `GET` | `/orders` | Authenticated | Get current user's order history |
| Orders | `POST` | `/orders` | Authenticated | Checkout cart atomically and decrement stock |
| Orders | `DELETE` | `/orders/{orderId}` | Authenticated | Cancel own order and restore stock |

---

## Code Highlight: Atomic Checkout & Live Stock

In `OrderService.checkout()`, validating stock, decrementing inventory, recording line items, and clearing the cart run inside a single `@Transactional` boundary so a failure on any item rolls back the entire order:

```java
@Transactional
public Order checkout(int userId) {
    ShoppingCart cart = shoppingCartService.getByUserId(userId);
    if (cart.getItems().isEmpty())
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shopping cart is empty.");

    // ... build and save Order with profile shipping address ...

    for (ShoppingCartItem cartItem : cart.getItems().values()) {
        Product product = productService.getById(cartItem.getProductId());
        if (product == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");

        if (product.getStock() < cartItem.getQuantity())
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Not enough stock for " + product.getName() + ". Only " + product.getStock() + " left."
            );

        product.setStock(product.getStock() - cartItem.getQuantity());
        productService.update(product.getProductId(), product);

        // ... save OrderLineItem ...
    }

    shoppingCartService.clearCart(userId);
    return savedOrder;
}
```

---

## Bug Fixes Implemented

1. **Product Search Bug (`ProductService.search`):** Removed the unintended featured-only filter so search returns both featured and non-featured products. Verified by `ProductServiceTest`.
2. **Product Update Bug (`ProductService.update`):** Added `existing.setStock(product.getStock());` so stock updates persist properly. Verified by `ProductServiceTest`.
3. **Cart Over-Stock Bug (`ShoppingCartService` & Cart UI):** Prevented adding/incrementing past `product.stock` on both backend and frontend. Verified by `ShoppingCartServiceTest`.
4. **Role Escalation on `/register` (`AuthenticationController.register`):** Restricted role assignment to authenticated `ROLE_ADMIN` callers. Verified by `AuthenticationControllerTest`.

---

## Screenshots

| Home & Staff Pick Audio Preview | Filter Crate & Catalog |
|---|---|
| ![Home and Staff Pick audio preview](docs/screenshots/home.png) | ![Filter crate and catalog](docs/screenshots/catalog.jpg) |

| Cart (Empty Crate State) | Orders (`Order placed`) |
|---|---|
| ![Empty cart state](docs/screenshots/cart.png) | ![Orders page](docs/screenshots/orders.png) |
