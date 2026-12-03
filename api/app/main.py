
"""Punto de entrada de MiniMarketAPI."""

from collections.abc import AsyncGenerator
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.database import crear_tablas
from app.routers import clientes, productos, ventas


@asynccontextmanager
async def lifespan(_: FastAPI) -> AsyncGenerator[None, None]:
    """Prepara la base de datos antes de recibir peticiones."""
    crear_tablas()
    yield


app = FastAPI(
    title="MiniMarketAPI",
    description="API REST para gestionar inventario, clientes y ventas de una tienda de barrio.",
    version="1.0.0",
    lifespan=lifespan,
)

app.include_router(productos.router)
app.include_router(clientes.router)
app.include_router(ventas.router)