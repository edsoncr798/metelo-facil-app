package com.sales.metelo_facil.Modelos;

import java.io.Serializable;

public class Usuario implements Serializable {
    private Integer ID;
    private String Nombre;
    private String Almacen;
    private Boolean Activo;

    public Integer getID() {
        return ID;
    }

    public String getNombre() {
        return Nombre;
    }

    public String getAlmacen() {
        return Almacen;
    }

    public Boolean getActivo() {
        return Activo;
    }
}
