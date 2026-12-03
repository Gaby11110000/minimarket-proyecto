package edu.poo.minimarket.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Venta {

    private Integer id;

    @JsonProperty("fecha_hora")
    private String fechaHora;

    private int cantidad;

    @JsonProperty("total_pagar")
    private double totalPagar;

    @JsonProperty("metodo_pago")
    private String metodoPago;

    private String estado = "pagada";

    @JsonProperty("producto_id")
    private int productoId;

    @JsonProperty("cliente_id")
    private int clienteId;

    /** Constructor vacío requerido por Jackson. */
    public Venta() {
    }

    /**
     * Crea una venta que aún no está registrada en la API.
     *
     * @param fechaHora  fecha y hora de la venta, por ejemplo 2026-12-03T10:30:00
     * @param cantidad   unidades vendidas
     * @param totalPagar valor total de la venta
     * @param metodoPago forma de pago, por ejemplo efectivo
     * @param estado     estado de la venta, por ejemplo pagada
     * @param productoId identificador del producto vendido
     * @param clienteId  identificador del cliente que compra
     */
    public Venta(String fechaHora, int cantidad, double totalPagar, String metodoPago,
                 String estado, int productoId, int clienteId) {
        this.fechaHora = fechaHora;
        this.cantidad = cantidad;
        this.totalPagar = totalPagar;
        this.metodoPago = metodoPago;
        this.estado = estado;
        this.productoId = productoId;
        this.clienteId = clienteId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getTotalPagar() {
        return totalPagar;
    }

    public void setTotalPagar(double totalPagar) {
        this.totalPagar = totalPagar;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public int getClienteId() {
        return clienteId;
    }

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    @Override
    public String toString() {
        return "[%d] %s - %d unid. - $%,.2f - %s - %s - producto %d - cliente %d"
                .formatted(id, fechaHora, cantidad, totalPagar, metodoPago, estado,
                        productoId, clienteId);
    }
}
