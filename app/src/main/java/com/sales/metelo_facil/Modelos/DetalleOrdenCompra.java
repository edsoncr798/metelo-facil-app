package com.sales.metelo_facil.Modelos;

import java.util.List;

public class DetalleOrdenCompra {
    private String Codigo;
    private String CodigoEAN;
    private String Descripcion;
    private Integer Factor;
    private Integer CantidadBase;
    private String Unidad;
    private String UnidadRef;
    private Boolean Revisado;
    private Integer CantidadBaseOriginal;
    private Boolean Nuevo;
    private String Observacion;
    private String FechaVencimiento;
    private String Lote;
    private Integer CantidadProveedor;
    //private List<Foto> Fotos;


    public Integer getCantidadProveedor() {
        return CantidadProveedor;
    }

    public void setCantidadProveedor(Integer cantidadProveedor) {
        CantidadProveedor = cantidadProveedor;
    }

    public String getFechaVencimiento() {
        return FechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        FechaVencimiento = fechaVencimiento;
    }

    public String getLote() {
        return Lote;
    }

    public void setLote(String lote) {
        Lote = lote;
    }

    public String getCodigo() {
        return Codigo;
    }

    public void setCodigo(String codigo) {
        Codigo = codigo;
    }

    public String getCodigoEAN() {
        return CodigoEAN;
    }

    public void setCodigoEAN(String codigoEAN) {
        CodigoEAN = codigoEAN;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String descripcion) {
        Descripcion = descripcion;
    }

    public Integer getFactor() {
        return Factor;
    }

    public void setFactor(Integer factor) {
        Factor = factor;
    }

    public Integer getCantidadBase() {
        return CantidadBase;
    }

    public void setCantidadBase(Integer cantidadBase) {
        CantidadBase = cantidadBase;
    }

    public String getUnidad() {
        return Unidad;
    }

    public void setUnidad(String unidad) {
        Unidad = unidad;
    }

    public String getUnidadRef() {
        return UnidadRef;
    }

    public void setUnidadRef(String unidadRef) {
        UnidadRef = unidadRef;
    }

    public Boolean getRevisado() {
        return Revisado;
    }

    public void setRevisado(Boolean revisado) {
        Revisado = revisado;
    }

    public Integer getCantidadBaseOriginal() {
        return CantidadBaseOriginal;
    }

    public void setCantidadBaseOriginal(Integer cantidadBaseOriginal) {
        CantidadBaseOriginal = cantidadBaseOriginal;
    }

    public Boolean getNuevo() {
        return Nuevo;
    }

    public void setNuevo(Boolean nuevo) {
        Nuevo = nuevo;
    }

    /*public List<Foto> getFotos() {
        return Fotos;
    }

    public void setFotos(List<Foto> fotos) {
        Fotos = fotos;
    }*/

    public String getObservacion() {
        return Observacion;
    }

    public void setObservacion(String observacion) {
        Observacion = observacion;
    }
}
