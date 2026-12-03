package com.intek.sigi.controllers.incapacidad;

import java.time.LocalDate;

public class RegistroIncapacidadRequest {

    private String documento;
    private String consecutivo;
    private String codigoTipoNovedad;
    private LocalDate fechaExpedicion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Integer dias;
    private String origen;
    private boolean esProrroga;

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getConsecutivo() { return consecutivo; }
    public void setConsecutivo(String consecutivo) { this.consecutivo = consecutivo; }

    public String getCodigoTipoNovedad() { return codigoTipoNovedad; }
    public void setCodigoTipoNovedad(String codigoTipoNovedad) { this.codigoTipoNovedad = codigoTipoNovedad; }

    public LocalDate getFechaExpedicion() { return fechaExpedicion; }
    public void setFechaExpedicion(LocalDate fechaExpedicion) { this.fechaExpedicion = fechaExpedicion; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public Integer getDias() { return dias; }
    public void setDias(Integer dias) { this.dias = dias; }

    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }

    public boolean isEsProrroga() { return esProrroga; }
    public void setEsProrroga(boolean esProrroga) { this.esProrroga = esProrroga; }
}