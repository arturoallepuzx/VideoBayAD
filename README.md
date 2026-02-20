# VideoBayAD


![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor-2.3.0-blueviolet?style=for-the-badge&logo=ktor)

**VideoBayAD** es una plataforma backend para la gestión de compra y venta de videos (películas y videojuegos) y el visionado de películas.

## Al iniciar

Este proyecto incluye una configuración automática de Docker Compose. Al iniciar *Application.kt* , se levantará automáticamente el contenedor de base de datos necesario para hacer las pruebas.
Crea automáticamente la base de datos, sus tablas y datos de prueba iniciales.

### Requisitos Previos
*   Java JDK 23+
*   Docker Desktop (Sino también se puede usar una máquina virtual)





##  Documentación


## Arquitectura MVC (Modelo-Vista-Controlador)

Aunque Ktor no impone una estructura estricta, este proyecto adapta el patrón **MVC** para organizar el código de manera lógica y escalable en una API REST.

### 1. Modelo 
Representa los datos y la lógica de negocio. En este proyecto, el "Modelo" se subdivide en tres paquetes para mayor claridad:

*   **Dominio (`org.art.VideoBayAD.domain`)**:
    *   Contiene los **DTOs** (Data Transfer Objects) como `UsuarioDTO`, `VideoDTO`.
    *   Son objetos puros de Kotlin (`data classes`) que definen *qué datos* viajan por el sistema.
*   **Datos (`org.art.VideoBayAD.data`)**:
    *   Define las tablas de base de datos con **Exposed** (`Usuarios`, `Video`, `Transacciones`).
    *   Es la capa más baja del modelo, encargada de la persistencia.
*   **Servicios (`org.art.VideoBayAD.services`)**:
    *   Contiene la **Lógica de Negocio**.
    *   Actúa como intermediario entre el Controlador y los Datos.
    *   Ejemplo: `TransaccionesService` verifica el stock antes de permitir una compra.

### 2. Vista 
En una API REST, no hay interfaz gráfica HTML. La "Vista" es la **representación JSON** que se envía al cliente.

*   El proyecto utiliza **Kotlinx Serialization** para transformar automáticamente los objetos del Modelo (DTOs) en respuestas JSON.
*   Cuando el servidor responde con `call.respond(video)`, la "Vista" es ese JSON resultante:
    ```json
    {"idVideo": 1,
    "titulo": "Mad God",
    "tipo": "MOVIE",
    "imdbCode": "tt15090124",
    "gameSerial": null,
    "videoUrl": "https://vidsrc-embed.ru/embed/movie/tt15090124",
    "precioCompra": 4.5,
    "precioVenta": 20.0,
    "stock": 2}
    ```

### 3. Controlador 
Gestiona las peticiones HTTP entrantes y decide qué hacer con ellas.

*   **Rutas (`org.art.VideoBayAD.routes`)**:
    *   Actúan como los controladores.
    *   Interceptan las peticiones (`GET`, `POST`, `PUT`, `DELETE`).
    *   Extraen los parámetros y el cuerpo de la petición.
    *   Llaman a la capa de **Servicios** (Modelo) para procesar la acción.
    *   Seleccionan la respuesta adecuada (Código HTTP + JSON) para devolver al cliente.

---

### Flujo de una Petición (Ejemplo MVC)

1.  **Usuario (Cliente)**: Envía `POST /transacciones`.
2.  **Controlador (`TransaccionRoutes.kt`)**: Recibe la petición y extrae el JSON.
3.  **Modelo (`TransaccionesService.kt`)**:
    *   Valida si el usuario existe.
    *   Verifica si hay stock del video.
    *   Calcula el total y registra la venta en la Base de Datos (`TransaccionesDAO`).
4.  **Vista (JSON)**: El servidor serializa el ID de la nueva transacción y lo envía de vuelta.

## Patrones de Diseño

*   **Repository/DAO Pattern**: Abstracción del acceso a datos en objetos DAO (`UsuariosDAO`, `VideoDAO`, `VideoDAO`).
*   **DTO (Data Transfer Object)**: Uso de objetos específicos (`UsuarioPublicDTO`, `LoginRequest`) para desacoplar la base de datos de la API pública.



---

# API Documentation

Guía de uso para los desarrolladores de la App Cliente. El servidor corre por defecto en `localhost`.

## Autenticación

### `/auth/login`

POST - Iniciar sesión de usuario



#### Request body

```json
{
  "mail": "admin@videobay.com",
  "password": "1234"
}
```

#### Response

*   **200 OK**: Login exitoso (Set-Cookie header `auth-session`).
*   **401 Unauthorized**: Credenciales incorrectas.

```json
"Login exitoso. Bienvenido, Art"
```

### `/auth/logout`

GET - Cerrar sesión


#### Response

*   **200 OK**: Sesión cerrada.

```json
"Sesión cerrada correctamente."
```

## Usuarios

### `/usuarios`

GET - Listar todos los usuarios (Vista Pública)


#### Response

*   **200 OK**: Lista de usuarios con información pública.

```json
[
  {
    "id": 1,
    "nombre": "Art",
    "fechaNacimiento": "2003-03-03"
  },
  {
    "id": 2,
    "nombre": "Laura",
    "fechaNacimiento": "2002-08-08"
  },
  {
    "id": 3,
    "nombre": "Atenea",
    "fechaNacimiento": "2000-05-15"
  }
]
```

### `/usuarios/{id}`

GET - Obtener un usuario específico (Vista Pública)

#### Parameters

- `id` - El ID del usuario (Int).



#### Response

*   **200 OK**
*   **404 Not Found**: Usuario no encontrado.

```json
{
  "id": 1,
  "nombre": "Art",
  "fechaNacimiento": "2003-03-03"
}
```

### `/usuarios`

POST - Crear nuevo usuario (Registro)


#### Request body

```json
{
  "id": 0,
  "nombre": "Nuevo Usuario",
  "mail": "nuevo@videobay.com",
  "password": "secretPassword",
  "fechaNacimiento": "1999-01-01"
}
```

#### Response

*   **200 OK**: Usuario creado.
*   **409 Conflict**: El email ya existe.
*   **403 Forbidden**: Debe ser mayor de edad.

```json
"Usuario creado correctamente"
```

### `/usuarios/{id}`

PUT - Actualizar usuario (Requiere Auth)

#### Parameters

- `id` - El ID del usuario (Int).

#### Request body

```json
{
  "id": 1,
  "nombre": "Art Updated",
  "mail": "admin@videobay.com",
  "password": "newPassword123",
  "fechaNacimiento": "2003-03-03"
}
```

#### Response

*   **200 OK**: Usuario actualizado.
*   **404 Not Found**: Usuario no encontrado.
* **401 Unauthorized**: No se ha iniciado sesión (falta cookie `auth-session`)
* **409 Conflict**: El email ya existe.
*   **403 Forbidden**: Debe ser mayor de edad.


```json
"Usuario actualizado correctamente"
```

### `/usuarios/{id}`

DELETE - Eliminar usuario (Requiere Auth)

#### Parameters

- `id` - El ID del usuario (Int).


#### Response

*   **200 OK**: Usuario eliminado.
*   **404 Not Found**: Usuario no encontrado.
* **401 Unauthorized**: No se ha iniciado sesión (falta cookie `auth-session`)

```json
"Usuario eliminado"
```

### `/usuarios/hacker`

GET - Listar todos los usuarios con datos sensibles (Solo para pruebas)
(Requiere Auth)

#### Response

*   **200 OK**: Lista completa incluyendo passwords y emails.
* **401 Unauthorized**: No se ha iniciado sesión (falta cookie `auth-session`)


```json
[
  {
    "id": 1,
    "nombre": "Art",
    "mail": "admin@videobay.com",
    "password": "1234",
    "fechaNacimiento": "2003-03-03"
  },
  ...
]
```

## Videos

### `/videos`

GET - Listar todos los videos

#### Response

*   **200 OK**

```json
[
  {
    "idVideo": 1,
    "titulo": "Mad God",
    "tipo": "MOVIE",
    "imdbCode": "tt15090124",
    "gameSerial": null,
    "videoUrl": "https://vidsrc-embed.ru/embed/movie/tt15090124",
    "precioCompra": 4.5,
    "precioVenta": 20.0,
    "stock": 2
  },
  {
    "idVideo": 4,
    "titulo": "Bloodborne",
    "tipo": "VIDEOGAME",
    "imdbCode": null,
    "gameSerial": "CUSA03173",
    "videoUrl": null,
    "precioCompra": 10.0,
    "precioVenta": 22.0,
    "stock": 9
  }
]
```

### `/videos/{id}`

GET - Obtener listar video por id

#### Parameters

- `id` - El ID del video (Int).



#### Response

*   **200 OK**
*   **404 Not Found**

```json
{
  "idVideo": 3,
  "titulo": "Ponyo",
  "tipo": "MOVIE",
  "imdbCode": "tt0876563",
  "gameSerial": null,
  "videoUrl": "https://vidsrc-embed.ru/embed/movie/tt0876563",
  "precioCompra": 3.5,
  "precioVenta": 12.0,
  "stock": 8
}
```

### `/videos/movie/{imdbCode}`

GET - Ver película con código IMDB

⚠️ Muy importante acceder a este endpoint desde el navegador directamente para que nos redirija a la película deseada

ENLACE DE PRUEBA: 
```json
http://127.0.0.1:8080/videos/movie/tt0876563
```

#### Parameters

- `imdbCode` - El código IMDB (String).



#### Response

*   **302 Found**: Redirección a la URL del video.
*   **200 OK**: JSON del video si no hay URL.
*   **404 Not Found**

### `/videos`

POST - video (Requiere Auth)


#### Request body

```json
{
  "idVideo": 0,
  "titulo": "Elden Ring",
  "tipo": "VIDEOGAME",
  "imdbCode": null,
  "gameSerial": "EL12345",
  "videoUrl": null,
  "precioCompra": 30.0,
  "precioVenta": 59.99,
  "stock": 10
}
```

#### Response

*   **201 Created**: Video registrado con éxito. Devuelve el ID generado.
*   **409 Conflict**: Ya existe un video con el mismo `imdbCode` or `gameSerial`.
*   **400 Bad Request**: Error en los datos proporcionados. Posibles causas:
    *   Faltan campos obligatorios (ej: `imdbCode` para películas).
    *   Campos inválidos para el tipo (ej: `videoUrl` o `imdbCode` en un videojuego).
    *   Formato JSON incorrecto.
*   **401 Unauthorized**: No se ha iniciado sesión (falta cookie `auth-session`).

### `/videos/{id}`

PUT - Actualizar video existente (Requiere Auth)

#### Parameters

- `id` - El ID del video (Int).

#### Request body

```json
{
  "idVideo": 4,
  "titulo": "Bloodborne: GOTY Edition",
  "tipo": "VIDEOGAME",
  "gameSerial": "CUSA03173",
  "precioCompra": 12.0,
  "precioVenta": 25.0,
  "stock": 15
}
```

#### Response

*   **200 OK**: Video actualizado correctamente.
*   **404 Not Found**: Video no encontrado.

* **409 Conflict**: Ya existe un video con el mismo `imdbCode` or `gameSerial`.
*   **400 Bad Request**: Error en los datos proporcionados. Posibles causas:
    *   Faltan campos obligatorios (ej: `imdbCode` para películas).
    *   Campos inválidos para el tipo (ej: `videoUrl` o `imdbCode` en un videojuego).
    *   Formato JSON incorrecto.
*   **401 Unauthorized**: No se ha iniciado sesión (falta cookie `auth-session`).

### `/videos/{id}`

DELETE - Eliminar  video (Requiere Auth)

#### Parameters

- `id` - El ID del video (Int).

#### Response

*   **200 OK**: Video eliminado.
*   **404 Not Found**: Video no encontrado.

## Transacciones

### `/transacciones`

GET - Listar transacciones


#### Response

*   **200 OK**

```json
[
  {
    "idTransaccion": 1,
    "idUsuario": 1,
    "idVideo": 1,
    "tipo": "COMPRA",
    "fecha": "2026-02-20",
    "cantidad": 1
  },
  ...
]
```

### `/transacciones/{id}`

GET - Obtener detalle de una transacción

#### Parameters

- `id` - El ID de la transacción (Int).

#### Request body

```json
[
  {
    "idTransaccion": 1,
    "idUsuario": 1,
    "idVideo": 1,
    "tipo": "COMPRA",
    "fecha": "2026-02-20",
    "cantidad": 1
  }
]
```

#### Response

*   **200 OK**
*   **404 Not Found**: Transacción no encontrada.
*   **400 Bad Request**: ID no válido.

### `/transacciones`

POST - Nueva transacción (Requiere Auth)



#### Request body

```json
{
  "idTransaccion": 0,
  "idUsuario": 2,
  "idVideo": 3,
  "tipo": "COMPRA",
  "fecha": "2026-02-20",
  "cantidad": 1
}
```

#### Response

*   **201 Created**: Devuelve el ID.
*   **409 Conflict**: Stock insuficiente.
*   **400 Bad Request**: Datos inválidos.



### `/transacciones/{id}`

PUT - Actualizar una transacción (Requiere Auth)

#### Parameters

- `id` - El ID de la transacción (Int).

#### Request body

```json
{
  "idTransaccion": 1,
  "idUsuario": 1,
  "idVideo": 1,
  "tipo": "COMPRA",
  "fecha": "2026-02-21",
  "cantidad": 5
}
```

#### Response

*   **200 OK**: Transacción actualizada correctamente.
*   **404 Not Found**: Transacción no encontrada.
*   **400 Bad Request**: ID no válido.

### `/transacciones/{id}`

DELETE - Eliminar una transacción (Requiere Auth)

#### Parameters

- `id` - El ID de la transacción (Int).

#### Response

*   **200 OK**: Transacción eliminada.
*   **404 Not Found**: Transacción no encontrada.

