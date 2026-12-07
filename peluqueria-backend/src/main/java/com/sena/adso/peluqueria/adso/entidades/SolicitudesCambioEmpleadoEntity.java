package com.sena.adso.peluqueria.adso.entidades;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "solicitudes_cambio_empleado")
public class SolicitudesCambioEmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "id_empleado", nullable = false)
    private Integer idEmpleado;

    @Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "especialidades_actuales", length = 255)
    private String especialidadesActuales;

    @Column(name = "especialidades_propuestas", nullable = false, length = 255)
    private String especialidadesPropuestas;

    @Column(name = "servicios_ids_propuestos", length = 255)
    private String serviciosIdsPropuestosCsv;

    @Column(name = "motivo", length = 255)
    private String motivo;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado = "PENDIENTE";

    @Column(name = "comentario_admin", length = 255)
    private String comentarioAdmin;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @Transient
    private String nombreEmpleado;

    @Transient
    private String usuarioEmpleado;

    @Transient
    private List<Integer> serviciosIdsPropuestos;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getEspecialidadesActuales() {
        return especialidadesActuales;
    }

    public void setEspecialidadesActuales(String especialidadesActuales) {
        this.especialidadesActuales = especialidadesActuales;
    }

    public String getEspecialidadesPropuestas() {
        return especialidadesPropuestas;
    }

    public void setEspecialidadesPropuestas(String especialidadesPropuestas) {
        this.especialidadesPropuestas = especialidadesPropuestas;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getComentarioAdmin() {
        return comentarioAdmin;
    }

    public void setComentarioAdmin(String comentarioAdmin) {
        this.comentarioAdmin = comentarioAdmin;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public LocalDateTime getFechaResolucion() {
        return fechaResolucion;
    }

    public void setFechaResolucion(LocalDateTime fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }

    public String getUsuarioEmpleado() {
        return usuarioEmpleado;
    }

    public void setUsuarioEmpleado(String usuarioEmpleado) {
        this.usuarioEmpleado = usuarioEmpleado;
    }

    public String getServiciosIdsPropuestosCsv() {
        return serviciosIdsPropuestosCsv;
    }

    public void setServiciosIdsPropuestosCsv(String serviciosIdsPropuestosCsv) {
        this.serviciosIdsPropuestosCsv = serviciosIdsPropuestosCsv;
    }

    public List<Integer> getServiciosIdsPropuestos() {
        return serviciosIdsPropuestos;
    }

    public void setServiciosIdsPropuestos(List<Integer> serviciosIdsPropuestos) {
        this.serviciosIdsPropuestos = serviciosIdsPropuestos;
    }
}
