package edu.poo.minimarket.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Producto {

    private Integer id;
    private String nombre;
    private String categoria;

    @JsonProperty("precio_unitario")
    private double precioUnitario;

    @JsonProperty("stock_disponible")
    private int stockDisponible;

    private boolean activo = true;

    /* Constructor vacío requerido por Jackson. */
    public Producto() {
    }

    /**
     * Crea un producto que aún no está registrado en la API.
     *
     * @param nombre          nombre del producto
     * @param categoria       categoría a la que pertenece
     * @param precioUnitario  precio de una unidad
     * @param stockDisponible unidades disponibles en inventario
     * @param activo          indica si el producto se puede vender
     */
    public Producto(String nombre, String categoria, double precioUnitario,
                    int stockDisponible, boolean activo) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioUnitario = precioUnitario;
        this.stockDisponible = stockDisponible;
        this.activo = activo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "[%d] %s (%s) - $%,.2f - stock %d - %s"
                .formatted(id, nombre, categoria, precioUnitario, stockDisponible,
                        activo ? "activo" : "inactivo");
    }
}
