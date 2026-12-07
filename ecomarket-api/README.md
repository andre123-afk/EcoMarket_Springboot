# EcoMarket API · Spring Boot

Mejora del proyecto **EcoMarket** (antes `Proyecto-HTML-Covilla`, solo HTML y CSS) usando lo visto en el curso de Spring Boot, **principalmente hasta la sesión 04**, con la misma estructura de las demos.

## Antes y después

| | Antes (HTML estático) | Ahora (Spring Boot) |
| --- | --- | --- |
| Productos | 12 tarjetas escritas a mano en `productos.html` | Guardados en MySQL y servidos por `/api/products` |
| Filtros | Checkbox + CSS que ocultan tarjetas | Consultas reales a la base de datos (categoría, stock, precio máximo) |
| Agregar/editar un producto | Editar el HTML | Panel **Admin** con POST, PUT y DELETE |
| Validación | Ninguna | Comprobaciones en el servicio (`validateRequest`) → 400 |
| Errores | — | `ResponseStatusException`: 404 si no existe, 409 si hay conflicto |

## Qué tema del curso se aplica en cada parte

| Sesión | Dónde se ve en el proyecto |
| --- | --- |
| **S01** Introducción | `EcoMarketApplication`, `@RestController`, `@GetMapping`, respuestas JSON con `Map` |
| **S02** Dependencias y beans | Un controller + un `@Service` por ruta (`Welcome`, `Store`, `Contact`, `Schedule`), inyección **por constructor** con campos `final` |
| **S03** Introducción a JPA | Entidades `Product` y `Category`, `@Entity`, `@Id`, `@GeneratedValue`, `@ManyToOne`, `JpaRepository` |
| **S04** CRUD con JPA (demo) | `ProductRequest` (DTO de entrada), POST/PUT/DELETE, `@Transactional`, `validateRequest`, consulta derivada, JPQL (`/available`) y SQL nativo (`/by-price`) |
| **S04** Labs 2 y 3 | `CategoryRequest`, CRUD de categorías, `existsByCategory_Id` y 409 al borrar una categoría con productos |

Como en la demo S04, los controllers devuelven las entidades (`Product`, `Category`) y la validación se hace a mano en el servicio. No se usan DTO de salida ni Bean Validation (`@Valid`), que son de S05, ni Swagger, `@ControllerAdvice`, Security, JWT o CORS.

El frontend en `static/` **no tiene lógica de negocio**: no filtra ni valida; solo llama a la API con `fetch` (como el frontend de la demo S04) y pinta el JSON.

## Estructura

```
ecomarket-api/
├── database/
│   ├── schema.sql              # Crea la BD ecomarket y las tablas
│   └── data.sql                # 4 categorías + los 12 productos del sitio original
├── src/main/java/edu/jhcp/springboot/ecomarket/
│   ├── EcoMarketApplication.java
│   ├── controller/             # Welcome, Store, Contact, Schedule, Category, Product
│   ├── service/                # Un servicio por controller
│   ├── repository/             # CategoryRepository, ProductRepository
│   ├── entity/                 # Category, Product
│   └── dto/                    # ProductRequest, CategoryRequest (solo entrada)
├── src/main/resources/
│   ├── application.properties
│   └── static/                 # El sitio EcoMarket original + js/catalogo.js, js/admin.js, views/admin.html
├── src/test/java/...           # ProductControllerTest (MockMvc, estilo S03), ProductServiceTest (Mockito, estilo S04)
└── ecomarket.postman_collection.json
```

## Cómo ejecutarlo

1. **MySQL:** abre MySQL Workbench (o la consola) y ejecuta en orden `database/schema.sql` y `database/data.sql`.
2. **Credenciales:** en `src/main/resources/application.properties` cambia `username` y `password` por los de tu MySQL.
3. **IntelliJ:** abre la carpeta `ecomarket-api` (el `pom.xml`) con JDK 21 y Maven **Bundled (Maven 3)**.
4. Ejecuta `EcoMarketApplication` (o `./mvnw spring-boot:run`).
5. Abre en el navegador:
   - Tienda: http://localhost:8081/
   - Catálogo conectado: http://localhost:8081/views/productos.html
   - Panel admin: http://localhost:8081/views/admin.html

Si la aplicación no arranca con `Schema-validation: missing table`, revisa que hayas ejecutado `schema.sql` en la base `ecomarket`.

## Endpoints

| Método | Ruta | Descripción | Respuestas |
| --- | --- | --- | --- |
| GET | `/api/welcome` | Estado de la API | 200 |
| GET | `/api/store` · `/api/contact` · `/api/schedule` | Datos de la tienda | 200 |
| GET | `/api/categories` | Lista de categorías | 200 |
| GET | `/api/categories/{id}` | Una categoría | 200, 404 |
| POST | `/api/categories` | Crear categoría `{"name": "..."}` | 201, 400, 409 |
| PUT | `/api/categories/{id}` | Cambiar el nombre | 200, 400, 404 |
| DELETE | `/api/categories/{id}` | Borrar categoría sin productos | 204, 404, 409 |
| GET | `/api/products` | Todos los productos | 200 |
| GET | `/api/products?categoryId=3` | Filtrar por categoría | 200 |
| GET | `/api/products/available` | Solo en stock | 200 |
| GET | `/api/products/by-price?maxPrice=10` | Precio máximo (SQL nativo) | 200, 400 |
| GET | `/api/products/{id}` | Un producto | 200, 404 |
| POST | `/api/products` | Crear producto | 201, 400, 404 |
| PUT | `/api/products/{id}` | Reemplazar datos de un producto | 200, 400, 404 |
| DELETE | `/api/products/{id}` | Eliminar producto | 204, 404 |

Ejemplo de cuerpo para POST/PUT:

```json
{
  "name": "Jabón de Carbón Activado",
  "description": "Jabón artesanal sin empaque plástico",
  "price": 5.50,
  "available": true,
  "imageUrl": "/img/products/img3.jpg",
  "categoryId": 3
}
```

## Pruebas

```bash
./mvnw test
```

- `ProductControllerTest`: como en S03, prueba con MockMvc las rutas GET, el parámetro `categoryId`, `/available`, `/by-price`, 404, 400 por parámetros no numéricos y 204 al borrar, sin MySQL.
- `ProductServiceTest`: como en S04, verifica con Mockito que la entrada se convierte en entidad, que los datos inválidos dan 400 sin tocar los repositorios, que una categoría inexistente da 404 y que un PUT o DELETE sobre un ID inexistente no inserta ni borra nada.

También puedes importar `ecomarket.postman_collection.json` en Postman.
