
"""Endpoints del recurso clientes."""

from typing import Annotated

from fastapi import APIRouter, HTTPException, Query, status
from sqlmodel import Session, select

from app.database import SessionDep
from app.models import Cliente, ClienteCreate, ClientePublic, Venta, VentaPublic

router = APIRouter(prefix="/clientes", tags=["Clientes"])


def obtener_cliente_o_404(cliente_id: int, session: Session) -> Cliente:
    """Busca un cliente por id o responde 404 si no existe."""
    cliente = session.get(Cliente, cliente_id)
    if cliente is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"No existe el cliente con id {cliente_id}",
        )
    return cliente


@router.get("", response_model=list[ClientePublic], summary="Listar clientes")
def listar_clientes(
    session: SessionDep,
    offset: Annotated[int, Query(ge=0)] = 0,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
):
    """Devuelve los clientes de forma paginada."""
    return session.exec(select(Cliente).offset(offset).limit(limit)).all()


@router.get("/{cliente_id}", response_model=ClientePublic, summary="Consultar un cliente")
def consultar_cliente(cliente_id: int, session: SessionDep):
    """Devuelve un cliente por su id."""
    return obtener_cliente_o_404(cliente_id, session)


@router.get(
    "/{cliente_id}/ventas",
    response_model=list[VentaPublic],
    summary="Listar las ventas de un cliente",
)
def listar_ventas_de_cliente(cliente_id: int, session: SessionDep):
    """Devuelve el historial completo de compras realizadas por un cliente."""
    obtener_cliente_o_404(cliente_id, session)
    return session.exec(select(Venta).where(Venta.cliente_id == cliente_id)).all()


@router.post(
    "",
    response_model=ClientePublic,
    status_code=status.HTTP_201_CREATED,
    summary="Crear un cliente",
)
def crear_cliente(datos: ClienteCreate, session: SessionDep):
    """Registra un cliente nuevo."""
    cliente = Cliente.model_validate(datos)
    session.add(cliente)
    session.commit()
    session.refresh(cliente)
    return cliente


@router.put("/{cliente_id}", response_model=ClientePublic, summary="Reemplazar un cliente")
def actualizar_cliente(cliente_id: int, datos: ClienteCreate, session: SessionDep):
    """Reemplaza todos los datos de un cliente existente."""
    cliente = obtener_cliente_o_404(cliente_id, session)
    cliente.sqlmodel_update(datos.model_dump())
    session.add(cliente)
    session.commit()
    session.refresh(cliente)
    return cliente


@router.delete(
    "/{cliente_id}",
    status_code=status.HTTP_204_NO_CONTENT,
    summary="Eliminar un cliente",
)
def eliminar_cliente(cliente_id: int, session: SessionDep) -> None:
    """Elimina un cliente, siempre que no tenga ventas asociadas."""
    cliente = obtener_cliente_o_404(cliente_id, session)
    if cliente.ventas:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail="No se puede eliminar un cliente que tiene ventas registradas",
        )
    session.delete(cliente)
    session.commit()