# Store API (`10-store`)

Spring Boot REST API for a computer store inventory system (`categories`, `suppliers`, and `products`), following the layered architecture (`controller` -> `service` -> `repository`) and PostgreSQL schema validation (`spring.jpa.hibernate.ddl-auto=validate`).

## 1. Database Setup (PostgreSQL / pgAdmin)

1. Create the database user and database (as `postgres`):
   ```sql
   CREATE USER store WITH PASSWORD 'store';
   CREATE DATABASE store OWNER store;
   ```
2. Open **Query Tool** on the `store` database **logged in as `store`**, paste [`database/schema.sql`](database/schema.sql), and execute (`F5`).

## 2. Run the Application

Open the project in IntelliJ IDEA and run `StoreApplication`, or run from terminal:

```bash
./mvnw spring-boot:run
```

If PostgreSQL is not installed yet and you want to test the API in Postman immediately using H2 in PostgreSQL mode (`ddl-auto=validate` against `schema-local.sql`):

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=local
```

Or run the packaged JAR in the background using [`start-store-api.bat`](start-store-api.bat) (and stop it with [`stop-store-api.bat`](stop-store-api.bat) when you want to free port `8080` for IntelliJ or PostgreSQL).

Configuration in `src/main/resources/application.properties`:
- `spring.datasource.url=jdbc:postgresql://localhost:5432/store`
- `spring.datasource.username=store`
- `spring.datasource.password=store`
- `spring.jpa.hibernate.ddl-auto=validate`

Swagger UI is available at `http://localhost:8080/swagger-ui.html` while the app is running.

## 3. Endpoints

### Categories (`/api/categories`)
- `GET /api/categories` — List all categories (includes computed `productCount` and `totalStockValue`)
- `GET /api/categories/{id}` — Get category by ID (includes computed `productCount` and `totalStockValue`)
- `GET /api/categories/{id}/products` — List all products in a category
- `POST /api/categories` — Create category (`201 Created`)
- `PUT /api/categories/{id}` — Update category (`200 OK`)
- `DELETE /api/categories/{id}` — Delete category (`204 No Content`, or `409` if products reference it)

### Suppliers (`/api/suppliers`)
- `GET /api/suppliers` — List all suppliers
- `GET /api/suppliers/{id}` — Get supplier by ID
- `GET /api/suppliers/{id}/products` — List all products by supplier
- `POST /api/suppliers` — Create supplier (`201 Created`)
- `PUT /api/suppliers/{id}` — Update supplier (`200 OK`)
- `DELETE /api/suppliers/{id}` — Delete supplier (`204 No Content`, or `409` if products reference it)

### Products (`/api/products`)
- `GET /api/products` — List all products
- `GET /api/products/{id}` — Get product by ID
- `POST /api/products` — Create product (`201 Created`)
- `PUT /api/products/{id}` — Update product (`200 OK`)
- `DELETE /api/products/{id}` — Delete product (`204 No Content`)
- `POST /api/products/{id}/sell` — Sell `quantity` (1..1000) and decrease `stock`
- `POST /api/products/{id}/restock` — Restock `quantity` (1..1000) and increase `stock`

## 4. Testing

- **Automated integration tests** (runs `database/schema.sql` with `ddl-auto=validate` on H2 in PostgreSQL mode):
  ```bash
  ./mvnw test
  ```
- **Postman Collection**: Import [`postman/Store-API.postman_collection.json`](postman/Store-API.postman_collection.json) into Postman. It includes all endpoints plus every `400`, `404`, and `409` error case with built-in test assertions.
- **HTTP File**: [`api-requests.http`](api-requests.http) is also included for IntelliJ HTTP Client / VS Code REST Client.
