
"""Endpoints del recurso productos."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import Producto, ProductoCreate, ProductoPublic

router = APIRouter(prefix="/productos", tags=["Productos"])


def obtener_producto_o_404(producto_id: int, session: Session) -> Producto:
    """Busca un producto por id o responde 404 si no existe."""
    producto = session.get(Producto, producto_id)
    if producto is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el producto con id {producto_id}",
        )
    return producto


@router.get("", response_model=list[ProductoPublic], summary="Listar y filtrar productos")
def listar_productos(
    session: SessionDep,
    categoria: str | None = None,
    activo: bool | None = None,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve los productos; permite filtrar por categoría y estado activo."""
    consulta = select(Producto)
    if categoria is not None:
        consulta = consulta.where(Producto.categoria == categoria)
    if activo is not None:
        consulta = consulta.where(Producto.activo == activo)
    return session.exec(consulta.offset(offset).limit(limit)).all()


@router.get("/{producto_id}", response_model=ProductoPublic, summary="Consultar un producto")
def consultar_producto(producto_id: int, session: SessionDep):
    """Devuelve un producto por su id."""
    return obtener_producto_o_404(producto_id, session)


@router.post(
    "",
    response_model=ProductoPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear un producto",
)
def crear_producto(datos: ProductoCreate, session: SessionDep):
    """Registra un producto nuevo en el inventario."""
    producto = Producto.model_validate(datos)
    session.add(producto)
    session.commit()
    session.refresh(producto)
    return producto


@router.put("/{producto_id}", response_model=ProductoPublic, summary="Reemplazar un producto")
def actualizar_producto(producto_id: int, datos: ProductoCreate, session: SessionDep):
    """Reemplaza todos los datos de un producto existente."""
    producto = obtener_producto_o_404(producto_id, session)
    producto.sqlmodel_update(datos.model_dump())
    session.add(producto)
    session.commit()
    session.refresh(producto)
    return producto


@router.delete(
    "/{producto_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar un producto",
)
def eliminar_producto(producto_id: int, session: SessionDep) -> None:
    """Elimina un producto, siempre que no tenga ventas asociadas."""
    producto = obtener_producto_o_404(producto_id, session)
    if producto.ventas:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar un producto que tiene ventas registradas",
        )
    session.delete(producto)
    session.commit()