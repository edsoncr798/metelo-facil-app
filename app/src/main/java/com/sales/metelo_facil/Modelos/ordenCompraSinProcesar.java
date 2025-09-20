package com.sales.metelo_facil.Modelos;

public class ordenCompraSinProcesar {
    private String NumeroOrdenCompra;
    private String Fecha;
    private String EstadoFacturacion;
    private String EstadoEntrega;
    private boolean Seleccionado;

    public String getNumeroOrdenCompra() {
        return NumeroOrdenCompra;
    }

    public void setNumeroOrdenCompra(String numeroOrdenCompra) {
        NumeroOrdenCompra = numeroOrdenCompra;
    }

    public String getFecha() {
        return Fecha;
    }

    public void setFecha(String fecha) {
        Fecha = fecha;
    }

    public String getEstadoFacturacion() {
        return EstadoFacturacion;
    }

    public void setEstadoFacturacion(String estadoFacturacion) {
        EstadoFacturacion = estadoFacturacion;
    }

    public String getEstadoEntrega() {
        return EstadoEntrega;
    }

    public void setEstadoEntrega(String estadoEntrega) {
        EstadoEntrega = estadoEntrega;
    }

    public boolean isSeleccionado() {
        return Seleccionado;
    }

    public void setSeleccionado(boolean seleccionado) {
        Seleccionado = seleccionado;
    }
}
