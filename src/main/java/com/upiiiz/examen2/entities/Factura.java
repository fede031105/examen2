package com.upiiiz.examen2.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;

@Table("facturas")
public class Factura {

    @Id
    private Long id;
    private String clienteNombre; // Aquí guardamos el nombre del paciente
    private Long servicioId;
    private Integer cantidad;
    private Double total;

    // Genera la fecha automáticamente al crear la factura
    private LocalDateTime fecha = LocalDateTime.now();

    // NUEVO: Control de estado de pago (Por defecto inicia sin pagar)
    private boolean pagada = false;

    // Constructores
    public Factura() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public Long getServicioId() { return servicioId; }
    public void setServicioId(Long servicioId) { this.servicioId = servicioId; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public boolean isPagada() { return pagada; }
    public void setPagada(boolean pagada) { this.pagada = pagada; }
}