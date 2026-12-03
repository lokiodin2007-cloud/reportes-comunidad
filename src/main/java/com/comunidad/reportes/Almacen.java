package com.comunidad.reportes;

import java.util.List;

/** Operaciones para guardar y consultar reportes. */
public interface Almacen {
    List<Reporte> listar() throws Exception;
    void crear(String nombre, String tipo, String ubicacion, String descripcion) throws Exception;
    boolean cambiarEstado(int id, String estado) throws Exception;
}
