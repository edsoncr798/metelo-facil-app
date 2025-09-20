package com.sales.metelo_facil.Modelos;

public class ordenCompraPendiente {
    private int ID;
    private String NumeroDocumento;
    private String NumeroOrdenCompra;
    private String Proveedor;
    private String FacturaProveedor;
    private String FechaRecepcion;
    private String GuiaTransportista;
    private boolean seleccionado;

    public String getGuiaTransportista() {
        return GuiaTransportista;
    }

    public void setGuiaTransportista(String guiaTransportista) {
        GuiaTransportista = guiaTransportista;
    }

    public int getID() {
        return ID;
    }

    public boolean isSeleccionado() {
        return seleccionado;
    }

    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public String getNumeroDocumento() {
        return NumeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        NumeroDocumento = numeroDocumento;
    }

    public String getNumeroOrdenCompra() {
        return NumeroOrdenCompra;
    }

    public void setNumeroOrdenCompra(String numeroOrdenCompra) {
        NumeroOrdenCompra = numeroOrdenCompra;
    }

    public String getProveedor() {
        return Proveedor;
    }

    public void setProveedor(String proveedor) {
        Proveedor = proveedor;
    }

    public String getFacturaProveedor() {
        return FacturaProveedor;
    }

    public void setFacturaProveedor(String facturaProveedor) {
        FacturaProveedor = facturaProveedor;
    }

    public String getFechaRecepcion() {
        return FechaRecepcion;
    }

    public void setFechaRecepcion(String fechaRecepcion) {
        FechaRecepcion = fechaRecepcion;
    }
}
