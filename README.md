# MiniMarket

https://github.com/Gaby11110000/minimarket-proyecto

Sistema de gestión para un minimarket (tienda de barrio): controla el **inventario de productos**, los **clientes**
(con su saldo pendiente o "fiado") y el **registro de ventas**.

Está formado por dos módulos que se comunican por HTTP:

* **`api/`** – API REST en **Python** (FastAPI + SQLModel + SQLite) que valida y guarda los datos.
* **`cliente/`** – aplicación de consola en **Java** que consume la API y ofrece menús para operar el negocio.

## Características

* CRUD completo de productos, clientes y ventas.
* Filtro de productos por categoría y estado (activo/inactivo) y paginación en todos los listados.
* Historial de compras por cliente (`GET /clientes/{id}/ventas`).
* Integridad referencial: una venta exige un producto y un cliente existentes, y no se pueden eliminar productos
  ni clientes que ya tienen ventas.
* Validación en dos niveles: el cliente Java avisa antes de enviar y la API vuelve a validar.
* Documentación interactiva (Swagger UI y ReDoc) y especificación OpenAPI 3.0 versionada en `docs/openapi.yaml`.

## Stack tecnológico

| Capa | Tecnología |
|------|------------|
| API | Python 3.10+, [FastAPI](https://fastapi.tiangolo.com/) 0.164.0, [SQLModel](https://sqlmodel.tiangolo.com/) 0.0.50 |
| Base de datos | SQLite (archivo `minimarket.db`) |
| Servidor ASGI | Uvicorn (incluido en `fastapi[standard]`) |
| Cliente | Java 17, Maven, `java.net.http.HttpClient`, [Jackson](https://github.com/FasterXML/jackson) 2.21.4 |
| Documentación | Docstrings estilo Google, Javadoc, OpenAPI 3.0.3, diagramas Mermaid |

## Arquitectura

El cliente Java sigue una arquitectura MVC con una capa de repositorios; solo `ApiClient` accede a la red. La API es
la única que lee y escribe en la base de datos.

```mermaid
flowchart LR
    U(["Cajero / administrador"])

    subgraph JAVA["Cliente Java - cliente/"]
        direction TB
        V["view<br/>ConsolaView"]
        C["controller<br/>menús · Validador"]
        R["repository<br/>CRUD genérico"]
        AC["ApiClient<br/>HttpClient + Jackson"]
        V --> C --> R --> AC
    end

    subgraph PY["API Python - api/app"]
        direction TB
        M["main.py"]
        RT["routers<br/>productos · clientes · ventas"]
        MD["models.py + database.py"]
        M --> RT --> MD
    end

    SQL[("SQLite<br/>minimarket.db")]

    U --> V
    AC -->|"HTTP + JSON<br/>127.0.0.1:8000"| M
    MD --> SQL
```

Los diagramas completos (componentes, clases Java y Python, secuencias de venta e inventario, y modelo
entidad-relación) están en [`docs/diagramas.md`](docs/diagramas.md).

### Modelo de datos

```
Producto 1 ──── * Venta * ──── 1 Cliente
```

| Entidad | Campos principales |
|---------|--------------------|
| `Producto` | `id`, `nombre`, `categoria`, `precio_unitario` (> 0), `stock_disponible` (≥ 0), `activo` |
| `Cliente` | `id`, `nombre`, `telefono`, `direccion`, `saldo_pendiente` (≥ 0) |
| `Venta` | `id`, `fecha_hora`, `cantidad` (> 0), `total_pagar` (> 0), `metodo_pago`, `estado`, `producto_id`, `cliente_id` |

## Estructura del proyecto

```
minimarket-proyecto/
├── api/                                  # Backend en Python
│   ├── requirements.txt
│   └── app/
│       ├── __init__.py
│       ├── main.py                       # Aplicación FastAPI y ciclo de vida
│       ├── database.py                   # Motor SQLite y dependencia de sesión
│       ├── models.py                     # Tablas SQLModel y esquemas Create/Public
│       └── routers/
│           ├── productos.py              # /productos
│           ├── clientes.py               # /clientes
│           └── ventas.py                 # /ventas
├── cliente/                              # Cliente de consola en Java
│   ├── pom.xml
│   └── src/main/java/edu/poo/minimarket/
│       ├── controller/                   # Main, menús, CRUD genérico y Validador
│       ├── model/                        # Producto, Cliente, Venta
│       ├── repository/                   # ApiClient, CrudRepository y repositorios
│       └── view/                         # ConsolaView
├── docs/
│   ├── openapi.yaml                      # Especificación OpenAPI 3.0
│   ├── diagramas.md                      # Diagramas Mermaid (renderizados en GitHub/GitLab)
│   ├── diagramas/*.mmd                   # Los mismos diagramas, un archivo por diagrama
│   └── HISTORIAL_COMMITS.md              # Historial de commits (Conventional Commits)
├── .gitignore
└── README.md
```

## Requisitos previos

* **Python 3.10 o superior** (el código usa la sintaxis `int | None`; se probó con Python 3.12).
* **JDK 17 o superior** y **Apache Maven 3.6.3 o superior**.
* `git` y, opcionalmente, `curl` para probar la API.

## Instalación y ejecución

### 1. API en Python

```bash
cd api

# Crear y activar un entorno virtual
python -m venv .venv
source .venv/bin/activate          # Windows (PowerShell): .venv\Scripts\Activate.ps1

# Instalar dependencias
pip install -r requirements.txt

# Ejecutar en modo desarrollo (recarga automática)
fastapi dev app/main.py
```

La API queda en <http://127.0.0.1:8000>:

* Swagger UI: <http://127.0.0.1:8000/docs>
* ReDoc: <http://127.0.0.1:8000/redoc>
* Esquema OpenAPI generado: <http://127.0.0.1:8000/openapi.json>

> **Importante:** ejecuta el comando **desde la carpeta `api/`**. La base de datos se crea como `./minimarket.db`
> relativa al directorio de trabajo, y las tablas se generan automáticamente al arrancar.

Para producción puedes usar `fastapi run app/main.py` (sin recarga automática).

### 2. Cliente en Java

Con la API ya en ejecución, en otra terminal:

```bash
cd cliente

# Compilar y ejecutar contra la API local (http://127.0.0.1:8000)
mvn compile exec:java

# O indicar otra dirección de la API
mvn compile exec:java -Dexec.args="http://192.168.1.50:8000"
```

Se abre un menú de consola:

| Menú principal | Submenú (productos / clientes / ventas) |
|----------------|------------------------------------------|
| `1` Gestionar productos | `1` Listar · `2` Consultar por id · `3` Registrar · `4` Reemplazar · `5` Eliminar |
| `2` Gestionar clientes | `6` (productos) Filtrar por categoría y estado |
| `3` Gestionar ventas | `6` (clientes) Ver ventas de un cliente |
| `0` Salir | `0` Volver |

Al reemplazar un registro, presionar **Enter** conserva el valor actual que se muestra entre corchetes.

## Ejemplos de uso de la API

Todos los ejemplos usan la API local. Los precios están en pesos colombianos.

**Crear un producto**

```bash
curl -X POST http://127.0.0.1:8000/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre": "Leche entera 1L", "categoria": "Lácteos", "precio_unitario": 4200, "stock_disponible": 40}'
```

```json
{ "id": 1, "nombre": "Leche entera 1L", "categoria": "Lácteos", "precio_unitario": 4200.0, "stock_disponible": 40, "activo": true }
```

**Crear un cliente**

```bash
curl -X POST http://127.0.0.1:8000/clientes \
  -H "Content-Type: application/json" \
  -d '{"nombre": "María Fernanda Rojas", "telefono": "3104567890", "direccion": "Cra 7 #45-12, Bogotá"}'
```

**Registrar una venta** (el producto y el cliente deben existir)

```bash
curl -X POST http://127.0.0.1:8000/ventas \
  -H "Content-Type: application/json" \
  -d '{"fecha_hora": "2026-12-03T10:30:00", "cantidad": 2, "total_pagar": 8400, "metodo_pago": "efectivo", "producto_id": 1, "cliente_id": 1}'
```

```json
{ "id": 1, "fecha_hora": "2026-12-03T10:30:00", "cantidad": 2, "total_pagar": 8400.0, "metodo_pago": "efectivo", "estado": "pagada", "producto_id": 1, "cliente_id": 1 }
```

**Listar y filtrar productos** (paginación con `offset` y `limit`, máximo 100)

```bash
curl "http://127.0.0.1:8000/productos?categoria=L%C3%A1cteos&activo=true&offset=0&limit=20"
```

**Consultar el historial de compras de un cliente**

```bash
curl http://127.0.0.1:8000/clientes/1/ventas
```

**Reemplazar un producto** (actualizar precio o stock; se envían todos los campos)

```bash
curl -X PUT http://127.0.0.1:8000/productos/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre": "Leche entera 1L", "categoria": "Lácteos", "precio_unitario": 4500, "stock_disponible": 35, "activo": true}'
```

**Eliminar** (responde `204` sin cuerpo; `409` si tiene ventas)

```bash
curl -X DELETE http://127.0.0.1:8000/productos/1
```

### Resumen de endpoints

| Método | Ruta | Descripción | Respuestas |
|--------|------|-------------|------------|
| GET | `/productos` | Listar y filtrar (`categoria`, `activo`, `offset`, `limit`) | 200, 422 |
| POST | `/productos` | Crear producto | 201, 422 |
| GET · PUT · DELETE | `/productos/{producto_id}` | Consultar, reemplazar y eliminar | 200/204, 404, 409 (DELETE), 422 |
| GET | `/clientes` | Listar (`offset`, `limit`) | 200, 422 |
| POST | `/clientes` | Crear cliente | 201, 422 |
| GET · PUT · DELETE | `/clientes/{cliente_id}` | Consultar, reemplazar y eliminar | 200/204, 404, 409 (DELETE), 422 |
| GET | `/clientes/{cliente_id}/ventas` | Historial de compras del cliente | 200, 404 |
| GET | `/ventas` | Listar (`offset`, `limit`) | 200, 422 |
| POST | `/ventas` | Crear venta | 201, 404, 422 |
| GET · PUT · DELETE | `/ventas/{venta_id}` | Consultar, reemplazar y eliminar | 200/204, 404, 422 |

La especificación completa, con esquemas y ejemplos, está en [`docs/openapi.yaml`](docs/openapi.yaml). Puedes
visualizarla pegándola en <https://editor.swagger.io> o con `npx @redocly/cli preview-docs docs/openapi.yaml`.

### Códigos de error

| Código | Cuándo ocurre | Cuerpo |
|--------|---------------|--------|
| `404` | El recurso, o el producto/cliente de una venta, no existe | `{"detail": "No existe el producto con id 99"}` |
| `409` | Se intenta eliminar un producto o cliente con ventas registradas | `{"detail": "No se puede eliminar un producto que tiene ventas registradas"}` |
| `422` | Datos inválidos (longitudes, números fuera de rango, tipos incorrectos) | `{"detail": [{"loc": ["body", "precio_unitario"], "msg": "Input should be greater than 0", ...}]}` |
| `500` | Error interno inesperado | `Internal Server Error` |

> FastAPI responde **422** ante datos inválidos, no 400; por eso la API nunca devuelve 400.

## Documentación del código

* **Python:** docstrings estilo Google en todos los módulos, clases y funciones. Los docstrings de los endpoints
  llevan un salto de página (`\f`) para que Swagger UI muestre solo el resumen.
* **Java:** Javadoc en todas las clases, interfaces y métodos (públicos y privados). Para generarlo:

  ```bash
  cd cliente
  mvn javadoc:javadoc    # genera target/site/apidocs/index.html
  ```

## Limitaciones conocidas

Comportamientos actuales de la API que conviene tener presentes:

* **El stock no se descuenta automáticamente.** Registrar, modificar o eliminar una venta no cambia
  `stock_disponible` del producto ni `saldo_pendiente` del cliente; el inventario se actualiza con
  `PUT /productos/{id}`.
* **`total_pagar` lo informa quien registra la venta;** la API no lo calcula a partir de `precio_unitario × cantidad`.
* **`fecha_hora` es texto libre** (5 a 40 caracteres); no se valida que sea una fecha ISO 8601.
* **No hay autenticación** ni CORS configurado; está pensada para uso en red local.
* **No hay pruebas automatizadas** en el repositorio.
* Los esquemas que muestra Swagger UI incluyen el texto de los docstrings de `models.py` como descripción.

## Historial de commits

El historial propuesto, siguiendo [Conventional Commits](https://www.conventionalcommits.org/es/v1.0.0/), está en
[`docs/HISTORIAL_COMMITS.md`](docs/HISTORIAL_COMMITS.md).
