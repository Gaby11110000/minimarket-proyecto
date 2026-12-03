package edu.poo.minimarket.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Cliente {

    private Integer id;
    private String nombre;
    private String telefono;
    private String direccion;

    @JsonProperty("saldo_pendiente")
    private double saldoPendiente;

    /*Constructor vacío requerido por Jackson */
    public Cliente() {
    }

    /**
     * Crea un cliente que aún no está registrado en la API.
     *
     * @param nombre         nombre completo del cliente
     * @param telefono       número de contacto
     * @param direccion      dirección de residencia
     * @param saldoPendiente valor que el cliente debe a la tienda
     */
    public Cliente(String nombre, String telefono, String direccion, double saldoPendiente) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.direccion = direccion;
        this.saldoPendiente = saldoPendiente;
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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(double saldoPendiente) {
        this.saldoPendiente = saldoPendiente;
    }

    @Override
    public String toString() {
        return "[%d] %s - tel. %s - %s - saldo $%,.2f"
                .formatted(id, nombre, telefono, direccion, saldoPendiente);
    }
}
