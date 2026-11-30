# Ejercicios de las clases y dónde están en el proyecto

| Clase | Tema | Ejercicio | Dónde está |
|-------|------|-----------|------------|
| 9 | Git y GitHub | Repo local, commits, rama + merge, push a GitHub | Historial de commits del repositorio |
| 10 | Spring Boot | Endpoint `GET /hello`, puerto 9090, `ProductoService` inyectado | `HelloController` (`GET /hello`), `ProductoController` + `ProductoService` por constructor; el puerto se cambia con `PORT=9090` o `server.port` en `application.properties` |
| 11 | API REST | CRUD de productos (GET, GET/{id}, POST, PUT, DELETE) probado con JSON | `ProductoController`, `pruebas.http` (el CRUD en memoria se reemplazó directamente por la base, ver clase 13) |
| 12 | MySQL + JPA | Entidad `Producto` con `@Entity`, `@Id`, `@GeneratedValue`; agregar `categoria` | `model/Producto.java` (la categoría es una entidad propia relacionada) y `ddl-auto=update` |
| 13 | CRUD con base | `ProductoRepository`, consultas `findByNombre...`, más atributos | `repository/ProductoRepository.java`, `service/ProductoService.java` |
| 14 | Frontend + CORS | `@CrossOrigin` / CORS global, catálogo real con botón de refrescar, manejo de `GET /productos/9999` | `config/CorsConfig.java`, `static/app.js` (botón *Actualizar lista*, *Buscar por ID* con mensaje de error amigable), `GlobalExceptionHandler` |
| 15 | Repaso y proyecto final | `ResponseEntity`, `@ControllerAdvice`, `@Query`, paquetes controller/service/repository/model/config | Todo el proyecto |
| 16 | Presentación | Demo backend + frontend, preguntas de entrevista | Ver guion de la demo más abajo |

## Preguntas para reflexionar (respuestas breves)
- **¿Por qué `ddl-auto=update` solo en desarrollo?** Genera/modifica tablas automáticamente; en producción puede alterar el
  esquema sin control. Ahí se usan migraciones versionadas (Flyway/Liquibase) y `validate`.
- **¿Por qué trabajar primero en memoria?** Permite validar rutas, JSON y lógica sin depender de la base; después solo cambia la capa `repository`.
- **¿Qué ventaja da el servidor embebido?** Se ejecuta con `java -jar` o desde el IDE, sin instalar ni configurar Tomcat aparte.
- **¿Por qué DTOs?** Se controla qué datos entran y salen, se evitan ciclos JSON entre entidades y la API no queda atada al modelo de la base.
- **¿Por qué excepciones no verificadas?** Spring solo revierte la transacción por defecto ante `RuntimeException`; así un pedido
  con un producto sin stock no deja descuentos a medias.

## Guion sugerido para la demo (Clase 16)
1. Problema: e-commerce de cursos de TechLab con stock, carrito y pedidos.
2. Mostrar la estructura de paquetes y el flujo controller → service → repository.
3. En el frontend: listar productos, buscar, crear uno, agregar al carrito, **realizar el pedido** y ver el historial.
4. Provocar el error de stock insuficiente (HTTP 400) y el 404 de un producto inexistente.
5. Cambiar el estado del pedido desde *Administración* y mostrar que al cancelar se devuelve el stock.
6. Retos: ordenar la transacción para no descontar stock a medias, el bloqueo optimista y la configuración de CORS.
