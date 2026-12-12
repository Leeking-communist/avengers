Group name: Avengers
Group members:Leeking 李雪健 2024904087
              Ricardo 李宇飞 2024904717
              Sky     谢楚天 2024903710

# Avengers - Bubble Tea Shop App

Java and Spring Boot Final Project (EPITA x Chang'an University, 2026).

## Team

| Member | Name | Student ID | Gitee | Branch | Ownership |
| :--- | :--- | :--- | :--- | :--- | :--- |
| A | Leeking (李雪健) | 2024904087 | leeking-leo | `menu` | Drinks, toppings, customers, cup pricing rules, customer order history, `CupPricingTest`, `MenuWebTest`, `CustomerWebTest` |
| B | Sky (谢楚天) | 2024903710 | XCT221919 | `orders` | Orders, cups, unified JSON errors, promotions, sales report, owner Basic Auth, AI drink hint, `DiscountCalcTest`, `OrderLifecycleTest`, `OrderWebTest` |
| C | Ricardo (李宇飞) | 2024904717 | yu_fei5 | `platform` | CORS, Dockerfile, Nginx single-port Docker Compose, CI workflow, bilingual frontend, `requests.http`, Metabase dashboard, `ReportWebTest` |

## Run Locally

Copy `docker-compose.yml` and `init.sql` from the course repository into this folder (both are ignored by `.gitignore`), then run:

```bash
export DEEPSEEK_API_KEY="optional_key_here"
docker compose -f docker-compose.yml -f docker-compose.api.yml up -d --build
```

Run the test suite:

```bash
mvn -B test
```

Services after startup:

- Web app (Nginx single-port entry): `http://localhost:8088`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

- Metabase dashboard: `http://localhost:3000` (connect to host `db`, port `5432`, database `bubbletea`, user `bubble`, password `bubble`)
- Owner Basic Auth for `GET /api/report`: `owner` / `owner123` (configurable via `OWNER_USERNAME` and `OWNER_PASSWORD`)

## Completed Features and Status

Core levels completed:

- Menu and customers API: `GET /api/drinks`, `GET /api/toppings`, `GET /api/customers`, `POST /api/customers`, `GET /api/customers/{id}/orders`.

- Order lifecycle API: create order, add cup with server-side validation and pricing (`CupPricing`), pay order with automatic promotion calculation (`DiscountCalc`), cancel order, and list or inspect orders.
- Unified JSON error handling (`GlobalErrors` and `ApiError`) for validation errors (`400`), missing records (`404`), and business-rule conflicts (`409`).
- Automated test suite: 7 test classes and 17 tests (`CupPricingTest`, `DiscountCalcTest`, `OrderLifecycleTest`, `MenuWebTest`, `CustomerWebTest`, `OrderWebTest`, `ReportWebTest`), all passing locally via `mvn -B test`.
- Full stack containerization with `Dockerfile`, `docker-compose.api.yml`, and `nginx.conf`, plus REST Client scenarios in `requests.http`.

Bonus features completed:

- Promotions engine (`STUDENT` 10% off, `DUO` 2nd cup 50% off, `BIG_ORDER` 500 fen off orders at or above 5000 fen; best single discount applied automatically at payment).

- Sales report endpoint (`GET /api/report`) protected by HTTP Basic Auth (`ShopSecurityConfig`).
- AI drink suggestion endpoint (`GET /api/customers/{id}/suggestion`) powered by `DrinkAdvisorService`, with an automatic local fallback when `DEEPSEEK_API_KEY` is unset.
- Single-port Nginx reverse proxy (`http://localhost:8088`) serving the bilingual EN/ZH frontend and forwarding `/api/*` to Spring Boot.
*CI workflows committed at .gitea/workflows/ci.yml and .github/workflows/ci.yml; verified green on GitHub Actions (17/17 tests passing): [https://github.com/Leeking-communist/avengers/actions](https://github.com/Leeking-communist/avengers/actions).

Known limitations:

- Gitee Go is a paid add-on, so live CI runs are executed on our GitHub mirror using .github/workflows/ci.yml.

- `GET /api/customers/{id}/suggestion` uses a local rule-based fallback when no `DEEPSEEK_API_KEY` is provided in the environment.
- No customer login or payment gateway is integrated; paying an order changes its status to `PAID` directly in PostgreSQL.

## Do You Understand?

### 1. The frontend sends `drinkId` and `toppings`, but never the price. Why does the server compute the price of a cup?

Browser requests are easy to edit in DevTools or curl, so a client could send a price of 0 fen if the backend trusted it. The server loads the official drink and topping prices from PostgreSQL and computes the total through `CupPricing` and `DiscountCalc`. Keeping pricing logic on the server also prevents the frontend and backend from disagreeing when menu prices or promotion rules change.

### 2. Why do we use `ddl-auto=validate` and not `create` here? What would `create` do to the data of the shop?

The course file `init.sql` already creates the five tables and seeds the shop menu when PostgreSQL starts. With `ddl-auto=validate`, Hibernate checks at startup that our JPA entities match the existing schema and fails fast if a column name or type is wrong. Using `create` would drop and recreate the tables on every restart, wiping out the menu, customers, and all order history.

### 3. Why do we store `PAID` as text in the database, and not as a number? Think about Metabase.

Annotating the status field with `@Enumerated(EnumType.STRING)` stores readable text (`NEW`, `PAID`, `CANCELLED`) instead of ordinal numbers (`0`, `1`, `2`). In Metabase, anyone building a chart or SQL query can filter `status = 'PAID'` immediately without checking Java source code to decode integers. Storing text also avoids silent data corruption if someone reorders or adds a value to `OrderStatus` later.

### 4. The toppings of a cup are saved as one text, `PEARL,PUDDING`. Your database course says this is not a clean design. Why? How would you do it better?

Packing multiple toppings into a single comma-separated string breaks first normal form (1NF). PostgreSQL cannot enforce a foreign key on each topping code, and querying top-selling toppings requires string splitting instead of a straightforward `GROUP BY`. A cleaner schema introduces a join table `cup_topping (cup_id, topping_code)` with foreign keys to `cup` and `topping`, plus a `quantity` column if customers can order extra portions of the same topping.

### 5. Why do you send DTOs to the frontend, and not your entities?

JPA entities reflect database tables and hold object graphs such as `Order -> Customer` and `Order -> List<Cup>`. Serializing entities directly can cause lazy-loading exceptions or circular JSON references, and it leaks internal persistence fields to clients. Java `record` DTOs (`DrinkDto`, `OrderDto`, `CustomerDto`, and others) expose only what each endpoint needs and keep the API response stable even if the database schema evolves.

### 6. Which classes of project 1 did you reuse without changes? Which ones did you change, and why?

We kept the domain enums (`CupSize`, `IceLevel`, `DrinkKind`, `OrderStatus`, `CustomerType`, `Promotion`), the cup pricing rules in `CupPricing`, and the discount rules in `DiscountCalc`, along with their unit test cases. We converted the core models (`Drink`, `Topping`, `Customer`, `Order`, `Cup`) into JPA `@Entity` classes using integer fen amounts to match `init.sql`. We also replaced console menus and in-memory collections with Spring Data JPA repositories, services, and REST controllers.

### 7. You worked at the same time. What helped you not to block each other? What was your worst merge conflict, and how did you solve it?

We split the project into three branches (`menu`, `orders`, and `platform`) and agreed on the REST URLs and DTO fields from the API contract up front so everyone could code and test in parallel. Our hardest merge issue happened during integration when two branches edited `pom.xml` (adding `spring-boot-starter-security-test` for Spring Boot 4 `@WebMvcTest`) and `README.md` concurrently, alongside an empty merge state in `ShopOrderService`. We resolved the files together, kept all required test dependencies, ran `mvn -B test` until all 17 tests passed, and pushed the merged result.

### 8. Stop your API and keep the frontend open. Click on the menu. What happens? Then explain what CORS is, in your own words.

When the API is stopped, clicking the menu fires a `fetch()` call that fails with a network error (`Failed to fetch` / `ERR_CONNECTION_REFUSED`), and the interface displays an error banner instead of drinks. CORS (Cross-Origin Resource Sharing) is a browser security rule that blocks JavaScript on one origin (protocol, host, and port, such as `localhost:5500`) from reading responses from another origin (`localhost:8080`) unless the server returns explicit `Access-Control-Allow-Origin` headers. In this project, `ShopCorsConfig` allows local development origins, and Nginx eliminates cross-origin requests in Docker by serving both from port `8088`.

### 9. Did you keep, change or rewrite the frontend? Why?

We kept the API contract and ordering workflow, and rebuilt `frontend/index.html` as a single-file, zero-dependency app with an English/Chinese switch, live cup price calculation, drink-rule validation, and an Owner Console connected to `GET /api/report`. Sticking to plain HTML, CSS, and vanilla JavaScript avoided adding a Node.js build pipeline and made it easy to serve directly through Nginx in Docker.

### 10. Search. Your API and the frontend run on two different ports. In a company, how do you put them on the internet together?

In production, teams put a reverse proxy (such as Nginx, Caddy, or a cloud load balancer) in front of both services behind one domain and HTTPS port (`443`). The proxy routes `/api/*` requests to the Spring Boot container on the private network and serves the frontend static files for all other paths. Clients only ever talk to one origin, which removes CORS overhead and keeps internal application ports off the public internet, matching how our `nginx.conf` exposes the stack on port `8088`.
