
package com.intek.sigi.services.incapacidad;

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

    public String getDocumento() {
        return documento;
    }

    public String getConsecutivo() {
        return consecutivo;
    }

    public String getCodigoTipoNovedad() {
        return codigoTipoNovedad;
    }

    public LocalDate getFechaExpedicion() {
        return fechaExpedicion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public Integer getDias() {
        return dias;
    }

    public String getOrigen() {
        return origen;
    }

    public boolean isEsProrroga() {
        return esProrroga;
    }
}
