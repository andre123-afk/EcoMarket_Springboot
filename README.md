# EcoMarket API · Spring Boot

Mejora del proyecto **EcoMarket** (antes `Proyecto-HTML-Covilla`, solo HTML y CSS) usando lo visto en el curso de Spring Boot, **sesiones 01 a 07**, con la misma estructura de las demos.

## Antes y después

| | Antes (HTML estático) | Ahora (Spring Boot) |
| --- | --- | --- |
| Productos | 12 tarjetas escritas a mano | Guardados en MySQL, con **stock**, servidos por `/api/products` |
| Destacados del inicio | 6 tarjetas a mano (nombres y precios que no coincidían) | `/api/products/featured` |
| Filtros | Checkbox + CSS que ocultan tarjetas | Consultas reales a la base de datos (categoría, stock, precio máximo) |
| Carrito y compra | Ícono 🛒 decorativo | Carrito, cotización, pedido y **pago simulado** calculados en el servidor |
| Contacto | Formulario con `action="#"` | Se guarda en MySQL (`/api/messages`) |
| Administración | Editar el HTML | Panel con pestañas: productos, categorías, pedidos y mensajes |
| Validación | Ninguna | DTO con `@Valid` → 400 con errores por campo |
| Errores | — | `ProblemDetail` (`application/problem+json`): 400, 404, 409, 500 |
| Documentación | — | Swagger UI en `/swagger-ui.html` |

## Qué tema del curso se aplica en cada parte

| Sesión | Dónde se ve en el proyecto |
| --- | --- |
| **S01** Introducción | `EcoMarketApplication`, `@RestController`, `@GetMapping`, JSON con `Map` |
| **S02** Dependencias y beans | Un controller + un `@Service` por ruta (`Welcome`, `Store`, `Contact`, `Schedule`); inyección **por constructor** |
| **S03** Introducción a JPA | Entidades, `@Entity`, `@ManyToOne`, `JpaRepository` |
| **S04** Gestión de BD con JPA | CRUD, `@Transactional` (crear un pedido es todo o nada), consultas derivadas (`findTop6By…`, `existsBy…`), JPQL (`/available`) y SQL nativo (`/by-price`) |
| **S05** API REST | DTO de entrada y salida (ninguna entidad sale del servicio), `@Valid` + Jakarta Validation, `201 Created` + `Location`, `204 No Content` |
| **S06** OpenAPI / Swagger | `springdoc-openapi`, `OpenApiConfig`, `@Tag`, `@Operation`, `@ApiResponses`, `@Schema` |
| **S07** Excepciones | `ResourceNotFoundException` (404), `BusinessConflictException` (409), `InvalidFilterException` (400, lab 2: precio negativo, estado o método desconocido), `GlobalExceptionHandler` con `ProblemDetail` y `errors` por campo |

Solo se usan anotaciones vistas en clase. Por eso los estados y métodos de pago son texto (`String`) validado en `OrderService`, sin `enum`/`@Enumerated`, y las validaciones son `@NotBlank`, `@NotNull`, `@Size`, `@Positive`, `@DecimalMin` y `@Digits`. No se usan Security, JWT ni CORS (S08–S09): el panel admin todavía no pide inicio de sesión.

### La lógica está en Spring Boot

El frontend (`static/`) **no calcula ni decide nada**: el carrito guarda solo `{productId, quantity}` en `localStorage`. Precios, subtotales, envío, total, si un producto se puede comprar, avisos de stock y qué estados puede tomar un pedido llegan siempre del servidor. Si alguien cambia el JavaScript, el servidor vuelve a validar todo.

## Reglas de negocio (en los servicios)

- **Envío:** 5.00 USD; gratis desde 50.00 USD (`OrderService`).
- **Pedido:** precios copiados al momento de comprar (`order_items.unit_price`); se descuenta el stock; si un producto no existe → 404; si no está publicado o no hay stock → 409 y no se guarda nada.
- **Pago simulado:** solo se envía el método (`NEQUI`, `PSE`, `TARJETA`, `CONTRA_ENTREGA`). El monto lo pone el servidor y **nunca se piden datos de tarjeta**. Pagar dos veces o pagar un pedido cancelado → 409.
- **Estados:** `PENDIENTE → PAGADO` (solo pagando) `→ ENVIADO → ENTREGADO`. Se puede `CANCELADO` desde `PENDIENTE` o `PAGADO`: devuelve el stock y el pago queda `REEMBOLSADO`. Cada pedido trae `nextStatuses` con los cambios permitidos.
- **Productos:** para eliminar uno, primero debe tener `available=false` (regla de la demo S07); si aparece en pedidos no se puede eliminar.
- **Categorías:** nombre único; no se elimina una categoría con productos.

## Estructura

```
ecomarket-api/
├── database/
│   ├── schema.sql              # Crea la BD (incluye el modelo explicado en un comentario)
│   └── data.sql                # 4 categorías + 12 productos con stock
├── src/main/java/com/ecomarket/
│   ├── EcoMarketApplication.java   # Con los LINKS DE PRUEBA en un comentario
│   ├── config/                 # OpenApiConfig (S06)
│   ├── controller/             # Welcome, Store, Contact, Schedule, Category, Product, Cart, Order, ContactMessage
│   ├── service/                # Toda la lógica de negocio
│   ├── repository/             # Spring Data JPA
│   ├── entity/                 # Category, Product, CustomerOrder, OrderItem, Payment, ContactMessage
│   ├── dto/                    # Request (con @Valid) y Response
│   └── exception/              # Excepciones propias + GlobalExceptionHandler (S07)
├── src/main/resources/static/
│   ├── index.html, views/      # productos, carrito, pedido, contacto, admin, blog, sobre-nosotros
│   ├── js/comun.js             # fetch a la API, lectura de ProblemDetail, contador del carrito
│   └── js/…                    # un archivo por página; solo pintan lo que responde la API
├── src/test/java/com/ecomarket/   # 37 pruebas, organizadas como en las demos (ver abajo)
└── ecomarket.postman_collection.json
```

## Cómo ejecutarlo

1. **MySQL**
   Ejecuta `database/schema.sql` y luego `database/data.sql`. Como en las demos, los scripts no borran nada y `IF NOT EXISTS` no modifica tablas ya creadas: si tenías la versión anterior de la base (sin `stock` ni pedidos), bórrala primero con `DROP DATABASE ecomarket;` y vuelve a ejecutar los dos scripts.
2. **Credenciales:** en `src/main/resources/application.properties` pon el usuario y la contraseña de tu MySQL. No subas tu contraseña real a GitHub.
3. **IntelliJ:** abre la carpeta `ecomarket-api` (el `pom.xml`) con JDK 21 y Maven **Bundled (Maven 3)**.
4. Ejecuta `EcoMarketApplication` (o `sh mvnw spring-boot:run`).
5. Abre en el navegador:
   - Tienda: http://localhost:8081/
   - Carrito: http://localhost:8081/views/carrito.html
   - Panel admin: http://localhost:8081/views/admin.html
   - Swagger UI: http://localhost:8081/swagger-ui.html

Si no arranca con `Schema-validation: missing table` o `missing column [stock]`, tu base es de la versión anterior: bórrala y ejecuta de nuevo `schema.sql` y `data.sql`.

## Endpoints

Todos están documentados y se pueden probar en **Swagger UI**.

| Método | Ruta | Descripción | Respuestas |
| --- | --- | --- | --- |
| GET | `/api/welcome` · `/api/store` · `/api/contact` · `/api/schedule` | Datos de la tienda | 200 |
| GET | `/api/categories` · `/api/categories/{id}` | Categorías | 200, 404 |
| POST | `/api/categories` | Crear `{"name": "..."}` | 201, 400, 409 |
| PUT | `/api/categories/{id}` | Renombrar | 200, 400, 404, 409 |
| DELETE | `/api/categories/{id}` | Borrar categoría sin productos | 204, 404, 409 |
| GET | `/api/products` (`?categoryId=3`) | Productos, opcionalmente por categoría | 200 |
| GET | `/api/products/available` | Publicados y con stock (JPQL) | 200 |
| GET | `/api/products/featured` | Destacados del inicio | 200 |
| GET | `/api/products/by-price?maxPrice=10` | Precio máximo (SQL nativo) | 200, 400 |
| GET | `/api/products/{id}` | Un producto | 200, 404 |
| POST | `/api/products` | Crear | 201, 400, 404 |
| PUT | `/api/products/{id}` | Reemplazar datos | 200, 400, 404 |
| DELETE | `/api/products/{id}` | Eliminar (debe estar despublicado y sin pedidos) | 204, 404, 409 |
| POST | `/api/cart/quote` | Cotizar carrito: precios, avisos, envío y total | 200, 400 |
| GET | `/api/orders` (`?status=PAGADO`) | Pedidos, del más reciente al más antiguo | 200, 400 |
| GET | `/api/orders/{id}` | Detalle con líneas, pago y `nextStatuses` | 200, 404 |
| POST | `/api/orders` | Crear pedido | 201, 400, 404, 409 |
| POST | `/api/orders/{id}/payment` | Pagar (simulado) | 201, 400, 404, 409 |
| PUT | `/api/orders/{id}/status` | Cambiar estado | 200, 400, 404, 409 |
| POST | `/api/messages` | Enviar mensaje de contacto | 201, 400 |
| GET | `/api/messages` | Mensajes recibidos | 200 |

Ejemplos de cuerpo:

```json
POST /api/orders
{
  "customerName": "Ana Pérez",
  "customerEmail": "ana@example.com",
  "customerPhone": "+57 300 123 4567",
  "shippingAddress": "Calle 10 # 5-20, Cúcuta",
  "items": [{ "productId": 1, "quantity": 2 }, { "productId": 3, "quantity": 1 }]
}

POST /api/orders/1/payment     { "method": "NEQUI" }
PUT  /api/orders/1/status      { "status": "ENVIADO" }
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

Ninguna prueba necesita MySQL (37 en total). Siguen los nombres y la forma de las demos:

- `ProductValidationTest` y `GlobalExceptionHandlerTest` (como en la demo S07): MockMvc con el validador real y el `GlobalExceptionHandler`. Prueban los 400 con `errors` por campo, 404/409/400/500 como `ProblemDetail`, 405/415, 201 + `Location` y que no se filtren datos internos.
- `OrderValidationTest`: lo mismo para los cuerpos de pedidos y pagos (incluida cada línea de la lista).
- `service/ProductServiceTest` (como en la demo S04): con Mockito. Cubre el mapeo DTO → entidad, el 404 por categoría, el precio máximo negativo (0 sí es válido) y las reglas de borrado.
- `service/OrderServiceTest`: envío y envío gratis, unión de productos repetidos, avisos del carrito, falta de stock (no guarda nada), descuento y devolución de stock, pago doble, valores desconocidos, reembolso al cancelar y transiciones inválidas.

También puedes importar `ecomarket.postman_collection.json` en Postman.
