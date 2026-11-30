# TechLab E-commerce — API REST (Trabajo Final Integrador)

API RESTful para un e-commerce de cursos, desarrollada con **Java 17 + Spring Boot 3 + Spring Data JPA + MySQL**.
Es la evolución del proyecto de consola de la pre-entrega (`Producto`, `Pedido`, `LineaPedido`,
`StockInsuficienteException`...) llevado a una API web con base de datos y un frontend que la consume.

## Tecnologías

- Java 17 o superior · Maven
- Spring Boot 3.5 (Web, Data JPA, Validation)
- MySQL 8 (driver `mysql-connector-j`)
- Frontend mínimo en HTML + CSS + JavaScript (`fetch`), servido por la misma aplicación

## Cómo ejecutarlo

### 1. Requisitos
- JDK 17 o 21. **Recomendado para IntelliJ:** `File > Project Structure > SDK > Download JDK` y elegir *Temurin 21*.
  (Con JDK 26 puede fallar el arranque de Hibernate porque su librería Byte Buddy todavía no lo soporta.)
- MySQL en `localhost:3306` con un usuario que pueda crear bases (por defecto `root`).

### 2. Configuración de la base
La aplicación crea sola la base `techlabdb` y las tablas al arrancar (`createDatabaseIfNotExist=true` y `ddl-auto=update`).
Solo hay que indicar el usuario/contraseña de tu MySQL. Por defecto usa `root` **sin contraseña**; si la tuya tiene, definí variables de entorno:

| Variable      | Valor por defecto | Descripción               |
|---------------|-------------------|---------------------------|
| `DB_HOST`     | `localhost`       | Host de MySQL             |
| `DB_PORT`     | `3306`            | Puerto                    |
| `DB_NAME`     | `techlabdb`       | Nombre de la base         |
| `DB_USER`     | `root`            | Usuario                   |
| `DB_PASSWORD` | *(vacío)*         | Contraseña                |

En IntelliJ: `Run > Edit Configurations > EcommerceApplication > Environment variables` → `DB_PASSWORD=tu_clave`.

### 3. Levantar la aplicación
- **IntelliJ:** abrir la carpeta (importa el `pom.xml`), esperar la descarga de dependencias y ejecutar `EcommerceApplication`.
- **Terminal:** `mvn spring-boot:run` (necesita Maven instalado, por ejemplo `brew install maven`).

Al iniciar, si la base está vacía se cargan **3 categorías, 10 cursos** (el catálogo de la pre-entrega) y **2 usuarios**
(`Administrador TechLab` id 1 y `Cliente Demo` id 2). Se desactiva con `app.seed.enabled=false`.

### 4. Probar
- **Frontend:** http://localhost:8080 (elegí un usuario arriba a la derecha).
- **API:** archivo [`pruebas.http`](pruebas.http) (IntelliJ HTTP Client), Postman o cURL:
  ```bash
  curl http://localhost:8080/api/productos
  curl -X POST http://localhost:8080/api/pedidos -H "Content-Type: application/json" \
       -d '{"usuarioId":2,"items":[{"productoId":1,"cantidad":2}]}'
  ```

## Arquitectura

```
src/main/java/com/techlab/ecommerce/
├── EcommerceApplication.java
├── controller/   Controladores REST (CategoriaController, ProductoController, UsuarioController, CarritoController, PedidoController)
├── service/      Lógica de negocio y transacciones
├── repository/   Interfaces Spring Data JPA
├── model/        Entidades JPA (Producto, Categoria, Usuario, Pedido, LineaPedido, Carrito, ItemCarrito) y enums (EstadoPedido, Rol)
├── dto/          Objetos de entrada/salida de la API con validaciones (records)
├── exception/    Excepciones propias y GlobalExceptionHandler (@RestControllerAdvice)
├── config/       CorsConfig y DataInitializer (datos de ejemplo)
└── util/         Mapeador entidad -> DTO
src/main/resources/
├── application.properties
└── static/       Frontend (index.html, app.js, styles.css, imagenes/)
```

Flujo: **controller → service → repository → MySQL**. Los controladores solo reciben/validan datos y delegan; los servicios
aplican las reglas del negocio y devuelven DTOs (la API nunca expone entidades JPA).

### Modelo de datos
`Categoria 1—N Producto` · `Usuario 1—N Pedido 1—N LineaPedido N—1 Producto` · `Usuario 1—1 Carrito 1—N ItemCarrito N—1 Producto`

## Endpoints

| Método | Ruta | Descripción | Códigos |
|--------|------|-------------|---------|
| GET | `/api/productos?nombre=&categoriaId=` | Lista / busca productos | 200 |
| GET | `/api/productos/{id}` | Detalle | 200, 404 |
| GET | `/api/productos/stock-bajo?umbral=` | Alerta de stock mínimo | 200 |
| POST | `/api/productos` | Crea producto | 201, 400, 404, 409 |
| PUT | `/api/productos/{id}` | Actualiza producto | 200, 400, 404, 409 |
| PATCH | `/api/productos/{id}/stock` | Ajusta el stock | 200, 400, 404 |
| DELETE | `/api/productos/{id}` | Elimina producto | 204, 404, 409 (tiene pedidos) |
| GET/POST/PUT/DELETE | `/api/categorias[/{id}]` | CRUD de categorías | 200/201/204, 400, 404, 409 |
| GET/POST/PUT | `/api/usuarios[/{id}]` | Usuarios (administración) | 200/201, 400, 404, 409 |
| GET | `/api/usuarios/{id}/carrito` | Ver carrito | 200, 404 |
| POST | `/api/usuarios/{id}/carrito/items` | Agrega producto al carrito (suma si ya estaba) | 201, 400, 404 |
| PUT | `/api/usuarios/{id}/carrito/items/{productoId}` | Cambia la cantidad | 200, 400, 404 |
| DELETE | `/api/usuarios/{id}/carrito/items/{productoId}` | Quita un producto | 200, 404 |
| DELETE | `/api/usuarios/{id}/carrito` | Vacía el carrito | 200 |
| POST | `/api/usuarios/{id}/carrito/checkout` | Convierte el carrito en pedido | 201, 400 |
| POST | `/api/pedidos` | Crea un pedido `{usuarioId, items:[{productoId,cantidad}]}` | 201, **400 sin stock**, 404 |
| GET | `/api/pedidos?estado=` | Lista pedidos (admin) | 200 |
| GET | `/api/pedidos/{id}` | Detalle de un pedido | 200, 404 |
| GET | `/api/usuarios/{id}/pedidos` | Historial del usuario | 200, 404 |
| PATCH | `/api/pedidos/{id}/estado` | Cambia el estado `{"estado":"CONFIRMADO"}` | 200, 400, 404 |

### Reglas de negocio
- **Pedidos:** al crearlos se valida el stock de *todos* los productos; si alguno no alcanza responde **400** con
  `Stock insuficiente para '<producto>': disponible X, solicitado Y` y no se modifica nada. Si alcanza, se descuenta el stock,
  se guarda el precio vigente en cada línea y el pedido queda `PENDIENTE`.
- **Estados:** `PENDIENTE → CONFIRMADO → ENVIADO → ENTREGADO`; se puede `CANCELADO` desde `PENDIENTE` o `CONFIRMADO`
  (devuelve el stock). Cualquier otro salto responde 400.
- **Alertas de stock:** cada producto tiene `stockMinimo`; `GET /api/productos/stock-bajo` lista los que llegaron a ese nivel.
- **Concurrencia:** `Producto` usa `@Version` (bloqueo optimista) para no vender de más con pedidos simultáneos (responde 409 para reintentar).
- **Integridad:** no se elimina una categoría con productos ni un producto que ya esté en un pedido (409).

### Formato de errores
Todos los errores salen con el mismo JSON, listo para mostrar en el frontend:
```json
{
  "timestamp": "2026-10-07T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Stock insuficiente para 'Curso de React Inicial': disponible 15, solicitado 9999",
  "path": "/api/pedidos",
  "detalles": null
}
```
Para errores de validación `detalles` lista cada campo (`precio: El precio debe ser mayor a cero`).

## Frontend y CORS
`index.html` reproduce el menú del enunciado: *Gestionar Productos, Gestionar Categorías, Ver Carrito, Realizar Pedido,
Historial de Pedidos, Administración (usuarios, stock bajo, estados de pedidos) y Salir*.
Se sirve desde Spring Boot (mismo origen, sin CORS). Si se abre desde otro origen (Live Server `:5500`, React `:3000`...)
llama a `http://localhost:8080` y funciona gracias a `CorsConfig`; los orígenes permitidos se cambian en
`app.cors.allowed-origins` (`application.properties`).

> **Alcance:** el curso no incluye autenticación; el "usuario" se elige en el frontend. Agregar Spring Security + JWT queda como mejora futura.

## Conceptos aplicados
POO (encapsulamiento, entidades con lógica propia como `Producto.descontarStock`), enums con reglas (`EstadoPedido`),
colecciones (`List`, `Map` para unir líneas repetidas), excepciones personalizadas **no verificadas** (para que Spring haga rollback),
inyección de dependencias por constructor, capas controller/service/repository, DTOs con Bean Validation, transacciones (`@Transactional`),
consultas derivadas y `@Query` en Spring Data, CORS, manejo global de errores y control de versiones con Git.

## Historial por clases
Ver [`docs/CLASES.md`](docs/CLASES.md): qué ejercicio de cada clase (9 a 16) quedó resuelto y dónde está en el proyecto.
