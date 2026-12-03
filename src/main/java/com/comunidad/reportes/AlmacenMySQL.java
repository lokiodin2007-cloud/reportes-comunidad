package com.comunidad.reportes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Guarda los reportes en MySQL usando consultas preparadas. */
public class AlmacenMySQL implements Almacen {
    private final String url;
    private final String usuario;
    private final String clave;

    public AlmacenMySQL(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    @Override
    public List<Reporte> listar() throws SQLException {
        String sql = "SELECT id, nombre, tipo, ubicacion, descripcion, estado, fecha "
                + "FROM reportes ORDER BY id DESC";
        List<Reporte> lista = new ArrayList<>();
        try (Connection c = conectar();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                lista.add(new Reporte(r.getInt("id"), r.getString("nombre"),
                        r.getString("tipo"), r.getString("ubicacion"),
                        r.getString("descripcion"), r.getString("estado"),
                        r.getString("fecha")));
            }
        }
        return lista;
    }

    @Override
    public void crear(String nombre, String tipo, String ubicacion, String descripcion)
            throws SQLException {
        String sql = "INSERT INTO reportes (nombre, tipo, ubicacion, descripcion) VALUES (?,?,?,?)";
        try (Connection c = conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nombre);
            p.setString(2, tipo);
            p.setString(3, ubicacion);
            p.setString(4, descripcion);
            p.executeUpdate();
        }
    }

    @Override
    public boolean cambiarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE reportes SET estado = ? WHERE id = ?";
        try (Connection c = conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, estado);
            p.setInt(2, id);
            return p.executeUpdate() == 1;
        }
    }
}
