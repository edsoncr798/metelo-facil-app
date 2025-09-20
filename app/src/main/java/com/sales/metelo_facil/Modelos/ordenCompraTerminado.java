package com.sales.metelo_facil.Modelos;

public class ordenCompraTerminado extends ordenCompraPendiente{
    private String FechaIngreso;
    private String Usuario;

    public String getFechaIngreso() {
        return FechaIngreso;
    }

    public void setFechaIngreso(String fechaIngreso) {
        FechaIngreso = fechaIngreso;
    }

    public String getUsuario() {
        return Usuario;
    }

    public void setUsuario(String usuario) {
        Usuario = usuario;
    }
}
