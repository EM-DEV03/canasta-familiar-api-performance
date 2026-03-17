package com.uniremington.canasta_familiar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "canasta_historial")
public class CanastaHistorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long itemId;

    @Column
    private Long canastaId;

    @Column(length = 120)
    private String nombreCanasta;

    @Column(nullable = false, length = 120)
    private String nombreProducto;

    @Column(nullable = false)
    private double precio;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private double subtotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoAccionHistorial accion;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaEvento;

    public CanastaHistorial() {
    }

    public CanastaHistorial(ItemCanasta item, TipoAccionHistorial accion) {
        this.itemId = item.getId();
        this.canastaId = item.getCanasta().getId();
        this.nombreCanasta = item.getCanasta().getNombre();
        this.nombreProducto = item.getNombre();
        this.precio = item.getPrecio();
        this.cantidad = item.getCantidad();
        this.subtotal = item.calcularSubtotal();
        this.accion = accion;
    }

    @PrePersist
    public void prePersist() {
        if (fechaEvento == null) {
            fechaEvento = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getItemId() {
        return itemId;
    }

    public Long getCanastaId() {
        return canastaId;
    }

    public void setCanastaId(Long canastaId) {
        this.canastaId = canastaId;
    }

    public String getNombreCanasta() {
        return nombreCanasta;
    }

    public void setNombreCanasta(String nombreCanasta) {
        this.nombreCanasta = nombreCanasta;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public double getPrecio() {
        return precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public TipoAccionHistorial getAccion() {
        return accion;
    }

    public LocalDateTime getFechaEvento() {
        return fechaEvento;
    }
}
