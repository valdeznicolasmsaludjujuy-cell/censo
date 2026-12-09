# API - Censo MS

Documentación de los endpoints del backend para consumir desde el frontend.

- **URL base:** `http://localhost:8080`
- **Prefijo de la API:** `/api`
- **Formato:** `application/json` (UTF-8)
- **Fechas:** ISO-8601 (`yyyy-MM-dd` para fechas, `yyyy-MM-ddTHH:mm:ss` para timestamps)

> El puerto se puede cambiar con la variable de entorno `SERVER_PORT` (por defecto `8080`).

---

## CORS (importante para el front)

Actualmente el backend **no tiene CORS configurado**, por lo que un front servido desde otro origen
(por ejemplo `http://localhost:5173` con Vite o `http://localhost:3000` con React) será bloqueado por el navegador.

Para habilitarlo, agregar una clase de configuración como esta:

```java
package com.censoms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
```

---

## Formato de errores

Todos los errores usan la misma estructura:

```json
{
  "status": 404,
  "mensaje": "No existe una persona con id 99",
  "campos": null,
  "timestamp": "2026-11-30T12:00:00Z"
}
```

| Campo      | Tipo                 | Descripción                                                    |
|------------|----------------------|----------------------------------------------------------------|
| `status`   | `number`             | Código HTTP.                                                   |
| `mensaje`  | `string`             | Mensaje legible del error.                                     |
| `campos`   | `object` \| `null`   | Errores por campo cuando la validación falla (si aplica).      |
| `timestamp`| `string`             | Momento en que ocurrió el error (UTC).                         |

Ejemplo de error de validación (`400`):

```json
{
  "status": 400,
  "mensaje": "Datos de la solicitud inválidos",
  "campos": {
    "apellidoNombre": "El apellido y nombre es obligatorio",
    "dni": "El DNI debe tener 7 u 8 dígitos"
  },
  "timestamp": "2026-11-30T12:00:00Z"
}
```

Códigos usados:

| Código | Situación                                  |
|--------|--------------------------------------------|
| `400`  | Datos inválidos (validación).              |
| `404`  | Recurso no encontrado.                     |
| `409`  | Recurso duplicado (DNI ya existente).      |
| `500`  | Error inesperado del servidor.             |

---

## Recurso: Personas

Base: `/api/personas`

### Modelo de respuesta (`Persona`)

```json
{
  "idPersona": 1,
  "apellidoNombre": "López, Ana",
  "dni": "12345678",
  "cuil": "20123456789",
  "sexo": "F",
  "fechaNacimiento": "1990-05-20",
  "titulo": "Licenciada en Enfermería",
  "createdAt": "2026-11-30T12:00:00",
  "updatedAt": "2026-11-30T12:00:00"
}
```

### Cuerpo de alta/edición (`PersonaRequest`)

| Campo            | Tipo     | Obligatorio | Restricciones                              |
|------------------|----------|-------------|--------------------------------------------|
| `apellidoNombre` | `string` | Sí          | Máximo 255 caracteres.                     |
| `dni`            | `string` | No          | 7 u 8 dígitos numéricos. Único.            |
| `cuil`           | `string` | No          | 11 dígitos numéricos. Único.               |
| `sexo`           | `string` | No          | Máximo 20 caracteres.                      |
| `fechaNacimiento`| `string` | No          | Fecha `yyyy-MM-dd`.                        |
| `titulo`          | `string` | No          | Máximo 255 caracteres.                     |
| `legajo`          | `object` | No          | Datos opcionales del legajo; ver campos abajo. |
| `novedades`       | `array`  | No          | Lista de novedades opcionales que se registran en la misma transacción. |
| `novedad`         | `object` | No          | Formato singular de compatibilidad; no se puede combinar con `novedades`. |

El objeto `legajo` puede incluir `idUdo`, `idSecretaria`, `idDireccion`, `idUnidad`,
`idSector`, `idRelacionLaboral`, `idCategoria`, `idAgrupamiento`, `idFuncion` e
`idDependencia`, `idTitulo` como identificadores numéricos opcionales. Se guarda junto con la persona en la
misma transacción. Si se envía al actualizar, los valores omitidos limpian la relación existente.
Para cambiar la UDO de un legajo existente, no se debe modificar `idUdo` directamente con `PUT`;
se debe solicitar un traslado y esperar la verificación de la UDO destino.
Cada elemento de `novedades` requiere `idTipoNovedad`, `fechaDesde` y `fechaHasta`
(`yyyy-MM-dd`); admite `observaciones`. `dias` se calcula y persiste como días calendario
inclusivos, contando ambas fechas. La fecha hasta no puede ser anterior a la fecha desde. El
campo singular `novedad` se mantiene por compatibilidad y no debe enviarse junto con la lista.

### Endpoints

| Método   | Ruta                      | Descripción                          | Éxito | Errores         |
|----------|---------------------------|--------------------------------------|-------|-----------------|
| `GET`    | `/api/personas`           | Lista todas las personas.            | `200` | —               |
| `GET`    | `/api/personas/{id}`      | Obtiene una persona por id.          | `200` | `404`           |
| `GET`    | `/api/personas/dni/{dni}` | Obtiene una persona por DNI.         | `200` | `404`           |
| `POST`   | `/api/personas`           | Crea una persona.                    | `201` | `400`, `409`    |
| `PUT`    | `/api/personas/{id}`      | Actualiza una persona existente.     | `200` | `400`, `404`, `409` |
| `DELETE` | `/api/personas/{id}`      | Elimina una persona.                 | `204` | `404`           |

---

### `GET /api/personas`

Lista todas las personas.

**Respuesta `200`:**

```json
[
  {
    "idPersona": 1,
    "apellidoNombre": "López, Ana",
    "dni": "12345678",
    "cuil": "20123456789",
    "sexo": "F",
    "fechaNacimiento": "1990-05-20",
    "titulo": "Licenciada en Enfermería",
    "createdAt": "2026-11-30T12:00:00",
    "updatedAt": "2026-11-30T12:00:00"
  }
]
```

---

### `GET /api/personas/{id}`

**Parámetros de ruta:**

| Parámetro | Tipo     | Descripción        |
|-----------|----------|--------------------|
| `id`      | `number` | Id de la persona.  |

**Respuesta `200`:** objeto `Persona`.
**Respuesta `404`:** error con `mensaje` "No existe una persona con id ...".

---

### `GET /api/personas/dni/{dni}`

**Parámetros de ruta:**

| Parámetro | Tipo     | Descripción        |
|-----------|----------|--------------------|
| `dni`     | `string` | DNI de la persona. |

**Respuesta `200`:** objeto `Persona`.
**Respuesta `404`:** error con `mensaje` "No existe una persona con DNI ...".

---

### `POST /api/personas`

Crea una persona. Devuelve `201 Created` con cabecera `Location: /api/personas/{id}` y el objeto creado.

**Cuerpo:**

```json
{
  "apellidoNombre": "López, Ana",
  "dni": "12345678",
  "cuil": "20123456789",
  "sexo": "F",
  "fechaNacimiento": "1990-05-20",
  "titulo": "Licenciada en Enfermería",
  "legajo": {
    "idUdo": 1,
    "idSecretaria": 2,
    "idDireccion": 3,
    "idUnidad": 4,
    "idSector": 5,
    "idRelacionLaboral": 1,
    "idCategoria": 1,
    "idAgrupamiento": 1,
    "idFuncion": 1,
    "idDependencia": 1,
    "idTitulo": 1
  },
  "novedades": [
    {
      "idTipoNovedad": 1,
      "fechaDesde": "2026-02-10",
      "fechaHasta": "2026-02-12",
      "observaciones": "Licencia anual"
    },
    {
      "idTipoNovedad": 1,
      "fechaDesde": "2026-03-05",
      "fechaHasta": "2026-03-05",
      "observaciones": "Día particular"
    }
  ]
}
```

**Respuesta `201`:** objeto `Persona` con `idPersona`, `createdAt` y `updatedAt`.
**Respuesta `400`:** datos inválidos.
**Respuesta `409`:** ya existe una persona con ese DNI (o CUIL único en base).

---

### `PUT /api/personas/{id}`

Actualiza una persona existente (reemplaza los campos enviados).

**Cuerpo:** igual a `POST /api/personas`.

**Respuesta `200`:** objeto `Persona` actualizado.
**Respuesta `400`:** datos inválidos.
**Respuesta `404`:** no existe la persona.
**Respuesta `409`:** el DNI pertenece a otra persona.

---

### `DELETE /api/personas/{id}`

Elimina una persona.

**Respuesta `204`:** sin contenido.
**Respuesta `404`:** no existe la persona.

### `GET /api/legajos/persona/{idPersona}`

Devuelve el legajo más reciente asociado a la persona, o `204 No Content` si aún no tiene uno.
Requiere la autoridad `PERSONAS_READ`.

### `GET /api/legajos`

Devuelve los legajos registrados con sus relaciones de título y función. Requiere la autoridad
`PERSONAS_READ`.

### Verificación de traslados entre UDO

El legajo debe estar marcado como afectado. La solicitud queda pendiente sin modificar la UDO del
legajo y solo aparece en la bandeja de revisión de la UDO destino. Una persona con acceso de
escritura a esa UDO puede aceptarla o rechazarla. Al aceptar, el legajo cambia a la UDO destino y
se limpian las relaciones de secretaría, dirección, unidad, sector y dependencia para que puedan
completarse nuevamente. Al rechazar, el legajo permanece en la UDO anterior.

| Método | Ruta | Descripción | Autoridad |
|---|---|---|---|
| `GET` | `/api/udos/destinos-traslado` | Lista UDO activas disponibles como destino. | `PERSONAS_READ` |
| `POST` | `/api/legajos/traslados/persona/{idPersona}` | Solicita el traslado y marca el legajo como afectado. Cuerpo: `{"idUdoDestino": 2, "afectado": true}`. | `PERSONAS_WRITE` |
| `GET` | `/api/legajos/traslados/pendientes` | Lista solicitudes pendientes para la UDO del usuario. Incluye UDO anterior y destino. | `PERSONAS_READ` |
| `POST` | `/api/legajos/traslados/{idTraslado}/decision` | Resuelve con `{"aceptado": true}` o `{"aceptado": false}`. | `PERSONAS_WRITE` |

### `GET /api/novedades/persona/{idPersona}`

Devuelve las novedades de una persona ordenadas por fecha desde. Incluye tipo, fechas, días
calculados y observaciones. Requiere la autoridad `PERSONAS_READ`.

---

## Cómo consumirlo desde el front

Ejemplo con `fetch`:

```javascript
const API = "http://localhost:8080/api";

// Listar
const personas = await fetch(`${API}/personas`).then(r => r.json());

// Obtener por id
const persona = await fetch(`${API}/personas/1`).then(r => r.json());

// Crear
const nueva = await fetch(`${API}/personas`, {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({
    apellidoNombre: "López, Ana",
    dni: "12345678",
    cuil: "20123456789",
    sexo: "F",
    fechaNacimiento: "1990-05-20",
    titulo: "Licenciada en Enfermería"
  })
});

// Actualizar
await fetch(`${API}/personas/1`, {
  method: "PUT",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ apellidoNombre: "López, Ana María" })
});

// Eliminar
await fetch(`${API}/personas/1`, { method: "DELETE" });
```

---

## Recursos aún no expuestos

Existen entidades en el dominio (`Agrupamiento`, `Categoria`, `Dependencia`, `Direccion`,
`Escalafon`, `Funcion`, `HistorialLaboral`, `Novedad`, `RelacionLaboral`, `Secretaria`,
`Sector`, `TipoNovedad`, `TipoUnidad`, `Titulo`, `UdoPresupuestaria`, `UnidadOrganizativa`)
**sin controladores REST todavía**. Solo `Personas` tiene endpoints disponibles.
