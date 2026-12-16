# EcoMarket API · Spring Boot
 
Mejora del proyecto **EcoMarket** (antes `Proyecto-HTML-Covilla`, solo HTML y CSS) usando lo visto en el curso de Spring Boot, **sesiones 01 a 09**, con la misma estructura de las demos.
 
El proyecto tiene dos partes separadas:
 
- **Backend** (esta carpeta): API REST con Spring Boot, MySQL, JWT y roles. Corre en `http://localhost:8081`.
- **Frontend** (`Ecomarket frontend/`): HTML, CSS y JavaScript que consumen la API con `fetch`.
 
## Antes y después
 
| | Antes (HTML estático) | Ahora (Spring Boot) |
| --- | --- | --- |
| Productos | 12 tarjetas escritas a mano | Guardados en MySQL, con **stock**, servidos por `/api/products` |
| Destacados del inicio | 6 tarjetas a mano (nombres y precios que no coincidían) | `/api/products/featured` |
| Filtros | Checkbox + CSS que ocultan tarjetas | Consultas reales a la base de datos (categoría, stock, precio máximo) |
| Carrito y compra | Ícono 🛒 decorativo | Carrito, cotización, pedido y **pago simulado** calculados en el servidor |
| Contacto | Formulario con `action="#"` | Se guarda en MySQL (`/api/messages`) |
| Clientes | No existían | Gestión de clientes con historial de pedidos (solo ADMIN) |
| Administración | Editar el HTML | Panel con **inicio de sesión** y pestañas: productos, categorías, pedidos y mensajes |
| Acceso | Todo abierto | **JWT + roles** (`ADMIN` / `CUSTOMER`) y **CORS** |
| Validación | Ninguna | DTO con `@Valid` → 400 con errores por campo |
| Errores | — | `ProblemDetail` (`application/problem+json`): 400, 401, 403, 404, 409, 500 |
| Documentación | — | Swagger UI en `/swagger-ui.html` (con botón **Authorize** para el token) |
 
## Qué tema del curso se aplica en cada parte
 
| Sesión | Dónde se ve en el proyecto |
| --- | --- |
| **S01** Introducción | `EcoMarketApplication`, `@RestController`, `@GetMapping`, JSON con `Map` |
| **S02** Dependencias y beans | Un controller + un `@Service` por ruta (`Welcome`, `Store`, `Contact`, `Schedule`); inyección **por constructor** |
| **S03** Introducción a JPA | Entidades, `@Entity`, `@ManyToOne`, `JpaRepository` |
| **S04** Gestión de BD con JPA | CRUD, `@Transactional` (crear un pedido es todo o nada), consultas derivadas (`findTop6By…`, `existsBy…`), JPQL (`/available`) y SQL nativo (`/by-price`) |
| **S05** API REST | DTO de entrada y salida (ninguna entidad sale del servicio), `@Valid` + Jakarta Validation, `201 Created` + `Location`, `204 No Content` |
| **S06** OpenAPI / Swagger | `springdoc-openapi`, `OpenApiConfig`, `@Tag`, `@Operation`, `@ApiResponses`, `@Schema` |
| **S07** Excepciones | `ResourceNotFoundException` (404), `BusinessConflictException` (409), `InvalidFilterException` (400), `GlobalExceptionHandler` con `ProblemDetail` y `errors` por campo |
| **S08** Spring Security y JWT | `SecurityConfig`, `AuthController` (`/api/auth/login`, `/api/auth/me`), `AuthService`, `JwtService`, contraseñas con BCrypt, sesión `STATELESS`, login en el panel admin |
| **S09** Roles y CORS | `hasRole("ADMIN")` por ruta, `denyAll()` para lo no declarado, `SecurityProblemHandlers` (401 y 403 como `ProblemDetail`) y política CORS para el frontend |
 
Solo se usan anotaciones vistas en clase. Por eso los estados y métodos de pago son texto (`String`) validado en `OrderService`, sin `enum`/`@Enumerated`, y las validaciones son `@NotBlank`, `@NotNull`, `@Size`, `@Positive`, `@DecimalMin` y `@Digits`.
 
### La lógica está en Spring Boot
 
El frontend **no calcula ni decide nada**: el carrito guarda solo `{productId, quantity}` en `localStorage`. Precios, subtotales, envío, total, si un producto se puede comprar, avisos de stock y qué estados puede tomar un pedido llegan siempre del servidor. Si alguien cambia el JavaScript, el servidor vuelve a validar todo.
 
## Seguridad (S08 y S09)
 
### Flujo de autenticación
 
1. El cliente envía `POST /api/auth/login` con `{ "username": "...", "password": "..." }`.
2. `AuthService` verifica las credenciales con `AuthenticationManager` (contraseñas con BCrypt).
3. `JwtService` emite un **JWT firmado con HS256** que lleva el usuario, los roles, el emisor y la expiración (15 minutos por defecto).
4. En cada petición protegida el cliente envía `Authorization: Bearer <token>`.
5. Spring Security valida firma, emisor y expiración, y convierte el claim `roles` en autoridades (`ROLE_ADMIN`, `ROLE_CUSTOMER`).
6. Sin token o con token inválido → **401**. Con token válido pero sin el rol necesario → **403**. Ambos llegan como `ProblemDetail`.
 
El frontend guarda el token **solo en memoria de la pestaña** (no usa `localStorage`, `sessionStorage` ni cookies). Al recargar la página hay que volver a iniciar sesión.
 
### Quién puede hacer qué
 
| Acceso | Rutas |
| --- | --- |
| **Público** | `POST /api/auth/login`, Swagger UI y `/v3/api-docs/**`; `GET` de `/api/welcome`, `/api/store`, `/api/contact`, `/api/schedule`, `/api/products/**`, `/api/categories/**`; `POST /api/cart/quote`, `POST /api/orders`, `POST /api/orders/{id}/payment`, `POST /api/messages`; `GET /api/orders/{id}` |
| **Autenticado** | `GET /api/auth/me` |
| **Solo ADMIN** | `POST/PUT/DELETE` de productos y categorías, `PUT /api/orders/{id}/status`, `GET /api/orders`, `GET /api/messages`, todo `/api/customers/**` |
| **Cualquier otra ruta** | Denegada (`anyRequest().denyAll()`) |
 
### Configuración
 
- La API es **sin estado**: `SessionCreationPolicy.STATELESS`, sin cookies; por eso CSRF está desactivado (el token va en una cabecera).
- **CORS:** solo se permite el origen de `ecomarket.cors.origin`, los métodos `GET`, `POST`, `PUT`, `DELETE` y las cabeceras `Authorization` y `Content-Type`. Se expone `Location`.
- El secreto JWT debe tener **al menos 32 caracteres**; si no, la aplicación no arranca.
- Las cuentas se definen en `application.properties` (`ecomarket.auth.*`) y viven **en memoria**: son cuentas de práctica del curso.
 
> ⚠️ Las credenciales y el secreto JWT de `application.properties` son solo didácticos. No los uses en producción ni subas tus contraseñas reales a GitHub.
 
## Reglas de negocio (en los servicios)
 
- **Envío:** 5.00 USD; gratis desde 50.00 USD (`OrderService`).
- **Pedido:** precios copiados al momento de comprar (`order_items.unit_price`); se descuenta el stock; si un producto no existe → 404; si no está publicado o no hay stock → 409 y no se guarda nada.
- **Pago simulado:** solo se envía el método (`NEQUI`, `PSE`, `TARJETA`, `CONTRA_ENTREGA`). El monto lo pone el servidor y **nunca se piden datos de tarjeta**. Pagar dos veces o pagar un pedido cancelado → 409.
- **Estados:** `PENDIENTE → PAGADO` (solo pagando) `→ ENVIADO → ENTREGADO`. Se puede `CANCELADO` desde `PENDIENTE` o `PAGADO`: devuelve el stock y el pago queda `REEMBOLSADO`. Cada pedido trae `nextStatuses` con los cambios permitidos.
- **Productos:** para eliminar uno, primero debe tener `available=false`; si aparece en pedidos no se puede eliminar.
- **Categorías:** nombre único; no se elimina una categoría con productos.
- **Clientes:** el correo es único; no se puede cambiar el correo de un cliente con pedidos ni eliminar a un cliente con pedidos (409).
 
## Estructura
 
```
EcoMarket_Springboot/
├── database/
│   ├── schema.sql              # Crea la BD (incluye el modelo explicado en un comentario)
│   └── data.sql                # Categorías y productos con stock
├── src/main/java/com/ecomarket/
│   ├── EcoMarketApplication.java
│   ├── config/                 # OpenApiConfig (S06), SecurityConfig (S08-S09)
│   ├── security/               # SecurityProblemHandlers: 401 y 403 como ProblemDetail
│   ├── controller/             # Auth, Welcome, Store, Contact, Schedule, Category, Product, Cart, Order, ContactMessage, Customer
│   ├── service/                # Toda la lógica de negocio + AuthService y JwtService
│   ├── repository/             # Spring Data JPA
│   ├── entity/                 # Category, Product, Customer, CustomerOrder, OrderItem, Payment, ContactMessage
│   ├── dto/                    # Request (con @Valid) y Response
│   └── exception/              # Excepciones propias + GlobalExceptionHandler (S07)
├── src/main/resources/
│   └── application.properties  # Base de datos, puerto, JWT, cuentas y CORS
├── src/test/java/com/ecomarket/   # Pruebas (ver abajo)
├── Ecomarket frontend/         # Frontend independiente
│   ├── index.html, views/      # inicio, productos, carrito, pedido, contacto, admin, blog, sobre-nosotros
│   ├── css/ e img/
│   └── js/                     # comun.js (fetch, token, carrito) y un archivo por página
└── ecomarket.postman_collection.json
```
 
## Cómo ejecutarlo
 
### 1. Backend
 
1. **MySQL:** ejecuta `database/schema.sql` y luego `database/data.sql`. Como en las demos, los scripts no borran nada y `IF NOT EXISTS` no modifica tablas ya creadas: si tenías una versión anterior de la base, bórrala primero con `DROP DATABASE ecomarket;` y vuelve a ejecutar los dos scripts.
2. **Credenciales:** en `src/main/resources/application.properties` pon el usuario y la contraseña de **tu** MySQL. No subas tu contraseña real a GitHub.
3. **IntelliJ:** abre la carpeta del `pom.xml` con JDK 21 y Maven **Bundled (Maven 3)**.
4. Ejecuta `EcoMarketApplication` (o `sh mvnw spring-boot:run`).
5. Swagger UI: http://localhost:8081/swagger-ui.html
 
### 2. Frontend
 
Abre `Ecomarket frontend/index.html` con el servidor integrado de IntelliJ (clic derecho → *Open in → Browser*). Se sirve desde `http://localhost:63342`, que es el origen permitido por CORS en `ecomarket.cors.origin`. El frontend llama a la API en `http://localhost:8081`.
 
Si sirves el frontend desde otro origen o puerto, cambia `ecomarket.cors.origin` en `application.properties`; si no, el navegador bloqueará las peticiones.
 
### 3. Probar rutas protegidas en Swagger
 
1. En `POST /api/auth/login` entra con una cuenta definida en `application.properties` (por ejemplo, la de `ecomarket.auth.admin.*`).
2. Copia el `token` de la respuesta, pulsa **Authorize** y pégalo.
3. Ya puedes probar las rutas con candado. Con la cuenta `CUSTOMER` las rutas de administración responden 403.
 
Si no arranca con `Schema-validation: missing table` o `missing column`, tu base es de una versión anterior: bórrala y ejecuta de nuevo `schema.sql` y `data.sql`.
 
## Endpoints
 
Todos están documentados y se pueden probar en **Swagger UI**. La columna *Acceso* indica quién puede llamarlos.
 
| Método | Ruta | Descripción | Acceso | Respuestas |
| --- | --- | --- | --- | --- |
| POST | `/api/auth/login` | Iniciar sesión, devuelve el JWT | Público | 200, 400, 401 |
| GET | `/api/auth/me` | Usuario y roles del token | Autenticado | 200, 401 |
| GET | `/api/welcome` · `/api/store` · `/api/contact` · `/api/schedule` | Datos de la tienda | Público | 200 |
| GET | `/api/categories` · `/api/categories/{id}` | Categorías | Público | 200, 404 |
| POST | `/api/categories` | Crear `{"name": "..."}` | ADMIN | 201, 400, 401, 403, 409 |
| PUT | `/api/categories/{id}` | Renombrar | ADMIN | 200, 400, 401, 403, 404, 409 |
| DELETE | `/api/categories/{id}` | Borrar categoría sin productos | ADMIN | 204, 401, 403, 404, 409 |
| GET | `/api/products` (`?categoryId=3`) | Productos, opcionalmente por categoría | Público | 200, 400 |
| GET | `/api/products/available` | Publicados y con stock (JPQL) | Público | 200 |
| GET | `/api/products/featured` | Destacados del inicio | Público | 200 |
| GET | `/api/products/by-price?maxPrice=10` | Precio máximo (SQL nativo) | Público | 200, 400 |
| GET | `/api/products/{id}` | Un producto | Público | 200, 404 |
| POST | `/api/products` | Crear | ADMIN | 201, 400, 401, 403, 404 |
| PUT | `/api/products/{id}` | Reemplazar datos | ADMIN | 200, 400, 401, 403, 404 |
| DELETE | `/api/products/{id}` | Eliminar (debe estar despublicado y sin pedidos) | ADMIN | 204, 401, 403, 404, 409 |
| POST | `/api/cart/quote` | Cotizar carrito: precios, avisos, envío y total | Público | 200, 400 |
| GET | `/api/orders` (`?status=PAGADO`) | Pedidos, del más reciente al más antiguo | ADMIN | 200, 400, 401, 403 |
| GET | `/api/orders/{id}` | Detalle con líneas, pago y `nextStatuses` | Público | 200, 404 |
| POST | `/api/orders` | Crear pedido | Público | 201, 400, 404, 409 |
| POST | `/api/orders/{id}/payment` | Pagar (simulado) | Público | 201, 400, 404, 409 |
| PUT | `/api/orders/{id}/status` | Cambiar estado | ADMIN | 200, 400, 401, 403, 404, 409 |
| POST | `/api/messages` | Enviar mensaje de contacto | Público | 201, 400 |
| GET | `/api/messages` | Mensajes recibidos | ADMIN | 200, 401, 403 |
| GET | `/api/customers` (`?search=ana`) | Clientes, filtro por nombre o correo | ADMIN | 200, 401, 403 |
| GET | `/api/customers/{id}` | Un cliente | ADMIN | 200, 401, 403, 404 |
| GET | `/api/customers/{id}/orders` | Historial de pedidos del cliente | ADMIN | 200, 401, 403, 404 |
| POST | `/api/customers` | Registrar cliente | ADMIN | 201, 400, 401, 403, 409 |
| PUT | `/api/customers/{id}` | Actualizar cliente | ADMIN | 200, 400, 401, 403, 404, 409 |
| DELETE | `/api/customers/{id}` | Eliminar cliente sin pedidos | ADMIN | 204, 401, 403, 404, 409 |
 
Ejemplos de cuerpo:
 
```json
POST /api/auth/login
{ "username": "admin", "password": "<la de application.properties>" }
 
POST /api/orders
{
  "customerName": "Ana Pérez",
  "customerEmail": "ana@example.com",
  "customerPhone": "+57 300 123 4567",
  "shippingAddress": "Calle 10 # 5-20, Cúcuta",
  "items": [{ "productId": 1, "quantity": 2 }, { "productId": 3, "quantity": 1 }]
}
 
POST /api/orders/1/payment     { "method": "NEQUI" }
PUT  /api/orders/1/status      { "status": "ENVIADO" }     (requiere Bearer token de ADMIN)
```
 
Un error siempre llega como `ProblemDetail`:
 
```json
{
  "type": "about:blank",
  "title": "Petición inválida",
  "status": 400,
  "detail": "Revisa los campos indicados en errors.",
  "instance": "urn:uuid:…",
  "errors": { "customerEmail": ["El correo es obligatorio"] }
}
```
 
## Pruebas
 
```bash
sh mvnw test
```
 
Ninguna prueba necesita MySQL. Siguen los nombres y la forma de las demos:
 
- `ProductValidationTest`, `OrderValidationTest`, `CustomerValidationTest` y `GlobalExceptionHandlerTest` (como en la demo S07): MockMvc con el validador real y el `GlobalExceptionHandler`. Prueban los 400 con `errors` por campo, 404/409/400/500 como `ProblemDetail`, 201 + `Location` y que no se filtren datos internos.
- `service/ProductServiceTest`, `service/OrderServiceTest` y `service/CustomerServiceTest` (como en la demo S04): con Mockito. Cubren el mapeo DTO → entidad, los 404, las reglas de borrado, envío y envío gratis, stock, pagos, reembolsos y transiciones de estado.
- `SecurityFlowTest` (S08-S09): login, token, 401 sin token, 403 con rol insuficiente y CORS.
- `JwtKeyTest` (S08): la clave JWT debe cumplir la longitud mínima.
 
También puedes importar `ecomarket.postman_collection.json` en Postman.
 
