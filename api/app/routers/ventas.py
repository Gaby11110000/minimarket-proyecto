
"""Endpoints del recurso ventas."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import Cliente, Producto, Venta, VentaCreate, VentaPublic

router = APIRouter(prefix="/ventas", tags=["Ventas"])


def obtener_venta_o_404(venta_id: int, session: Session) -> Venta:
    """Busca una venta por id o responde 404 si no existe."""
    venta = session.get(Venta, venta_id)
    if venta is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe la venta con id {venta_id}",
        )
    return venta


def validar_relaciones(producto_id: int, cliente_id: int, session: Session) -> None:
    """Responde 404 si el producto o el cliente indicados no existen."""
    if session.get(Producto, producto_id) is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el producto con id {producto_id}",
        )
    if session.get(Cliente, cliente_id) is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el cliente con id {cliente_id}",
        )


@router.get("", response_model=list[VentaPublic], summary="Listar ventas")
def listar_ventas(
    session: SessionDep,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve las ventas registradas de forma paginada."""
    return session.exec(select(Venta).offset(offset).limit(limit)).all()


@router.get("/{venta_id}", response_model=VentaPublic, summary="Consultar una venta")
def consultar_venta(venta_id: int, session: SessionDep):
    """Devuelve una venta por su id."""
    return obtener_venta_o_404(venta_id, session)


@router.post(
    "",
    response_model=VentaPublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear una venta",
)
def crear_venta(datos: VentaCreate, session: SessionDep):
    """Registra una venta asociada a un producto y un cliente existentes."""
    validar_relaciones(datos.producto_id, datos.cliente_id, session)
    venta = Venta.model_validate(datos)
    session.add(venta)
    session.commit()
    session.refresh(venta)
    return venta


@router.put("/{venta_id}", response_model=VentaPublic, summary="Reemplazar una venta")
def actualizar_venta(venta_id: int, datos: VentaCreate, session: SessionDep):
    """Reemplaza todos los datos de una venta existente."""
    venta = obtener_venta_o_404(venta_id, session)
    validar_relaciones(datos.producto_id, datos.cliente_id, session)
    venta.sqlmodel_update(datos.model_dump())
    session.add(venta)
    session.commit()
    session.refresh(venta)
    return venta


@router.delete(
    "/{venta_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar una venta",
)
def eliminar_venta(venta_id: int, session: SessionDep) -> None:
    """Elimina una venta por su id."""
    venta = obtener_venta_o_404(venta_id, session)
    session.delete(venta)
    session.commit()