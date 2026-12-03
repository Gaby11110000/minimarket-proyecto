
"""Modelos de tabla y esquemas de entrada y salida de MiniMarketAPI."""

from sqlmodel import Field, Relationship, SQLModel


# ==================== MODELO 1: PRODUCTO ====================
class ProductoBase(SQLModel):
    """Atributos comunes de un producto."""

    nombre: str = Field(min_length=2, max_length=100)
    categoria: str = Field(min_length=2, max_length=60)
    precio_unitario: float = Field(gt=0)
    stock_disponible: int = Field(ge=0)
    activo: bool = True


class Producto(ProductoBase, table=True):
    """Tabla de productos en SQLite."""

    id: int | None = Field(default=None, primary_key=True)
    ventas: list["Venta"] = Relationship(back_populates="producto")


class ProductoCreate(ProductoBase):
    """Datos que envía el cliente para crear o reemplazar un producto."""


class ProductoPublic(ProductoBase):
    """Datos de un producto que devuelve la API."""

    id: int


# ==================== MODELO 2: CLIENTE ====================
class ClienteBase(SQLModel):
    """Atributos comunes de un cliente."""

    nombre: str = Field(min_length=2, max_length=100)
    telefono: str = Field(min_length=7, max_length=20)
    direccion: str = Field(min_length=3, max_length=150)
    saldo_pendiente: float = Field(default=0.0, ge=0)


class Cliente(ClienteBase, table=True):
    """Tabla de clientes en SQLite."""

    id: int | None = Field(default=None, primary_key=True)
    ventas: list["Venta"] = Relationship(back_populates="cliente")


class ClienteCreate(ClienteBase):
    """Datos que envía el cliente para crear o reemplazar un cliente."""


class ClientePublic(ClienteBase):
    """Datos de un cliente que devuelve la API."""

    id: int


# ==================== MODELO 3: VENTA ====================
class VentaBase(SQLModel):
    """Atributos comunes de una venta."""

    fecha_hora: str = Field(min_length=5, max_length=40)
    cantidad: int = Field(gt=0)
    total_pagar: float = Field(gt=0)
    metodo_pago: str = Field(min_length=3, max_length=30)
    estado: str = Field(default="pagada", min_length=3, max_length=30)
    producto_id: int = Field(foreign_key="producto.id")
    cliente_id: int = Field(foreign_key="cliente.id")


class Venta(VentaBase, table=True):
    """Tabla de ventas. Cada venta pertenece a un producto y a un cliente."""

    id: int | None = Field(default=None, primary_key=True)
    producto: Producto | None = Relationship(back_populates="ventas")
    cliente: Cliente | None = Relationship(back_populates="ventas")


class VentaCreate(VentaBase):
    """Datos que envía el cliente para crear o reemplazar una venta."""


class VentaPublic(VentaBase):
    """Datos de una venta que devuelve la API."""

    id: int