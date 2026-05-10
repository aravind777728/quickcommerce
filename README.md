# ⚡ QuickCommerce — Hyperlocal Delivery System

A **full-stack Quick Commerce platform** inspired by Zepto, Blinkit, and Swiggy Instamart — built for **local shopkeepers**.

Built with **Java 17 + Spring Boot 3 + MySQL** backend and **vanilla HTML/CSS/JS** frontend.

---

## 🏗️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3, Maven |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Database | MySQL 8, Spring Data JPA, Hibernate |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Code Gen | Lombok |

---

## 🚀 Quick Start

### Prerequisites
- **Java 17+** (JDK)
- **Maven 3.8+**
- **MySQL 8+** (running on port 3306)

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/quickcommerce.git
cd quickcommerce
```

### 2. Create MySQL Database
```sql
CREATE DATABASE quickcommerce_db;
```
> The app will auto-create tables via `spring.jpa.hibernate.ddl-auto=update`.

### 3. Update Database Credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### 4. Run the Application
```bash
mvn spring-boot:run
```

### 5. Access the Application
| URL | Description |
|-----|-------------|
| http://localhost:8080 | Frontend (Landing Page) |
| http://localhost:8080/swagger-ui.html | Swagger API Docs |
| http://localhost:8080/login.html | Login Page |
| http://localhost:8080/register.html | Register Page |

---

## 👤 User Roles

| Role | Can Do |
|------|--------|
| **CUSTOMER** | Browse shops, browse products, add to cart, place orders, view orders |
| **SHOPKEEPER** | Create shop, add products, update inventory, accept/reject orders |
| **DELIVERY_PARTNER** | View assigned deliveries, mark picked up, mark delivered |
| **ADMIN** | View all users, shops, orders; suspend/activate users |

---

## 📡 API Endpoints

### Authentication (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT |

### Shops
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/shops` | Public | Browse all shops |
| GET | `/api/shops/{id}` | Public | Get shop details |
| GET | `/api/shops/my` | SHOPKEEPER | Get my shop |
| POST | `/api/shops` | SHOPKEEPER | Create shop |
| PUT | `/api/shops/{id}` | SHOPKEEPER | Update shop |

### Products
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/products` | Public | All products |
| GET | `/api/products/{id}` | Public | Product details |
| GET | `/api/products/shop/{shopId}` | Public | Products by shop |
| GET | `/api/products/search?keyword=x` | Public | Search products |
| POST | `/api/products` | SHOPKEEPER | Add product |
| PUT | `/api/products/{id}` | SHOPKEEPER | Update product |
| DELETE | `/api/products/{id}` | SHOPKEEPER | Delete product |

### Orders
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/orders` | CUSTOMER | Place order |
| GET | `/api/orders/my` | CUSTOMER | My orders |
| GET | `/api/orders/shop` | SHOPKEEPER | Orders for my shop |
| PUT | `/api/orders/{id}/accept` | SHOPKEEPER | Accept order |
| PUT | `/api/orders/{id}/reject` | SHOPKEEPER | Reject order |

### Delivery
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/delivery/assigned` | DELIVERY_PARTNER | My deliveries |
| PUT | `/api/delivery/{id}/pickup` | DELIVERY_PARTNER | Mark picked up |
| PUT | `/api/delivery/{id}/deliver` | DELIVERY_PARTNER | Mark delivered |

### Admin
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/admin/users` | ADMIN | All users |
| GET | `/api/admin/shops` | ADMIN | All shops |
| GET | `/api/admin/orders` | ADMIN | All orders |
| PUT | `/api/admin/users/{id}/toggle-status` | ADMIN | Suspend/activate user |

---

## 🧪 Postman Testing

### 1. Register a Customer
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
    "name": "John Customer",
    "email": "john@gmail.com",
    "password": "password123",
    "role": "CUSTOMER"
}
```

### 2. Login
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
    "email": "john@gmail.com",
    "password": "password123"
}
```
> Copy the `token` from the response.

### 3. Register a Shopkeeper
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
    "name": "Ramesh Shop",
    "email": "ramesh@gmail.com",
    "password": "password123",
    "role": "SHOPKEEPER"
}
```

### 4. Create Shop (use Shopkeeper's token)
```
POST http://localhost:8080/api/shops
Authorization: Bearer <shopkeeper_token>
Content-Type: application/json

{
    "shopName": "Ramesh Fresh Groceries",
    "shopAddress": "123 MG Road, Bangalore",
    "description": "Fresh fruits, vegetables, and dairy"
}
```

### 5. Add Product
```
POST http://localhost:8080/api/products
Authorization: Bearer <shopkeeper_token>
Content-Type: application/json

{
    "name": "Fresh Milk (1L)",
    "description": "Farm fresh cow milk",
    "price": 60.00,
    "quantity": 50
}
```

### 6. Place Order (use Customer's token)
```
POST http://localhost:8080/api/orders
Authorization: Bearer <customer_token>
Content-Type: application/json

{
    "shopId": 1,
    "deliveryAddress": "456 Park Avenue, Bangalore",
    "items": [
        { "productId": 1, "quantity": 2 }
    ]
}
```

---

## 🔐 Creating an Admin User

Insert directly into MySQL:
```sql
INSERT INTO users (name, email, password, role, active)
VALUES ('Admin', 'admin@quickcommerce.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'ADMIN', true);
```
> Password: `password123` (BCrypt hashed). Generate your own at https://bcrypt-generator.com/

---

## 🌐 Deployment

### Railway
1. Push code to GitHub
2. Go to [railway.app](https://railway.app)
3. Create new project → Deploy from GitHub repo
4. Add MySQL plugin
5. Set environment variables for DB credentials
6. Railway auto-detects Maven and builds

### Render
1. Push code to GitHub
2. Go to [render.com](https://render.com)
3. New Web Service → Connect GitHub repo
4. Build command: `mvn clean package -DskipTests`
5. Start command: `java -jar target/quickcommerce-1.0.0.jar`
6. Add environment variables for DB credentials

---

## 📂 Project Structure

```
quickcommerce/
├── pom.xml
├── .gitignore
├── README.md
├── src/main/java/com/quickcommerce/
│   ├── QuickCommerceApplication.java
│   ├── config/WebConfig.java
│   ├── security/
│   │   ├── JwtUtil.java
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── SecurityConfig.java
│   │   └── CustomUserDetailsService.java
│   ├── auth/
│   │   ├── controller/AuthController.java
│   │   ├── service/AuthService.java
│   │   └── dto/{RegisterRequest,LoginRequest,AuthResponse}.java
│   ├── user/
│   │   ├── entity/{User,Role}.java
│   │   ├── repository/UserRepository.java
│   │   ├── service/AdminService.java
│   │   ├── controller/AdminController.java
│   │   └── dto/UserDto.java
│   ├── shop/
│   │   ├── entity/Shop.java
│   │   ├── repository/ShopRepository.java
│   │   ├── service/ShopService.java
│   │   ├── controller/ShopController.java
│   │   └── dto/ShopDto.java
│   ├── product/
│   │   ├── entity/Product.java
│   │   ├── repository/ProductRepository.java
│   │   ├── service/ProductService.java
│   │   ├── controller/ProductController.java
│   │   └── dto/ProductDto.java
│   ├── order/
│   │   ├── entity/{Order,OrderItem,OrderStatus}.java
│   │   ├── repository/{OrderRepository,OrderItemRepository}.java
│   │   ├── service/OrderService.java
│   │   ├── controller/OrderController.java
│   │   └── dto/{OrderDto,OrderItemDto,CartItemDto,PlaceOrderRequest}.java
│   ├── delivery/
│   │   ├── service/DeliveryService.java
│   │   └── controller/DeliveryController.java
│   └── exception/
│       ├── GlobalExceptionHandler.java
│       ├── ResourceNotFoundException.java
│       └── BadRequestException.java
├── src/main/resources/
│   ├── application.properties
│   └── static/
│       ├── css/style.css
│       ├── js/{api,auth,app}.js
│       ├── index.html
│       ├── login.html
│       ├── register.html
│       ├── shops.html
│       ├── products.html
│       ├── orders.html
│       ├── dashboard.html
│       └── admin.html
└── src/test/java/.../QuickCommerceApplicationTests.java
```

---

## 📤 Push to GitHub

```bash
git init
git add .
git commit -m "Initial commit: QuickCommerce Hyperlocal Delivery System"
git branch -M main
git remote add origin https://github.com/your-username/quickcommerce.git
git push -u origin main
```

---

## 📜 License

This project is for educational purposes. Built as a learning project.
