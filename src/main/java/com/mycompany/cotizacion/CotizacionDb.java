package com.mycompany.cotizacion;

import java.sql.*;

public class CotizacionDb implements dbMetodos {
    // Usuario y contraseña de MySQL para esta práctica
    private static final String CONTRASENA = "cotiza123";

    private Connection conexion;
    public String error = "";

    @Override
    public boolean abrir() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/cotizaciones");
            String user = System.getenv().getOrDefault("DB_USER", "cotiza");
            String password = System.getenv().getOrDefault("DB_PASSWORD", CONTRASENA);
            conexion = DriverManager.getConnection(url, user, password);
            return true;
        } catch (ClassNotFoundException | SQLException e) {
            error = e.getMessage();
            return false;
        }
    }

    @Override
    public boolean cerrar() {
        try {
            if (conexion != null) {
                conexion.close();
            }
            return true;
        } catch (SQLException e) {
            error = e.getMessage();
            return false;
        }
    }

    private int guardar(Cotizacion c, boolean update) {
        if (!abrir()) {
            return -1;
        }
        String sql = update
                ? "UPDATE cotizacion SET numCotizacion=?, descripcion=?, precio=?, porcentaje=?, plazo=?, fecha=?, status=? WHERE idCotizacion=?"
                : "INSERT INTO cotizacion(numCotizacion, descripcion, precio, porcentaje, plazo, fecha, status) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement p = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, c.getNumCotizacion());
            p.setString(2, c.getDescripcion());
            p.setFloat(3, c.getPrecio());
            p.setFloat(4, c.getPorcentaje());
            p.setInt(5, c.getPlazo());
            p.setDate(6, c.getFecha());
            p.setInt(7, c.getStatus());
            if (update) {
                p.setInt(8, c.getIdCotizacion());
            }
            int r = p.executeUpdate();
            if (!update) {
                try (ResultSet k = p.getGeneratedKeys()) {
                    if (k.next()) {
                        return k.getInt(1);
                    }
                }
            }
            return r;
        } catch (SQLException e) {
            error = e.getMessage();
            return -1;
        } finally {
            cerrar();
        }
    }

    @Override
    public int insertar(Object obj) {
        return guardar((Cotizacion) obj, false);
    }

    @Override
    public int actualizar(Object obj) {
        return guardar((Cotizacion) obj, true);
    }

    private int estado(int id, int status) {
        if (!abrir()) {
            return -1;
        }
        try (PreparedStatement p = conexion.prepareStatement("UPDATE cotizacion SET status=? WHERE idCotizacion=?")) {
            p.setInt(1, status);
            p.setInt(2, id);
            return p.executeUpdate();
        } catch (SQLException e) {
            error = e.getMessage();
            return -1;
        } finally {
            cerrar();
        }
    }

    @Override
    public int habilitar(int id) {
        return estado(id, 1);
    }

    @Override
    public int deshabilitar(int id) {
        return estado(id, 0);
    }

    @Override
    public Object buscar(int id) {
        return buscarCampo("idCotizacion", id);
    }

    @Override
    public Object buscar(String num) {
        return buscarCampo("numCotizacion", num);
    }

    private Cotizacion buscarCampo(String campo, Object valor) {
        if (!abrir()) {
            return null;
        }
        try (PreparedStatement p = conexion.prepareStatement("SELECT * FROM cotizacion WHERE " + campo + "=?")) {
            p.setObject(1, valor);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return new Cotizacion(
                            r.getInt("idCotizacion"),
                            r.getString("numCotizacion"),
                            r.getString("descripcion"),
                            r.getFloat("porcentaje"),
                            r.getFloat("precio"),
                            r.getInt("plazo"),
                            r.getDate("fecha"),
                            r.getInt("status")
                    );
                }
            }
        } catch (SQLException e) {
            error = e.getMessage();
        } finally {
            cerrar();
        }
        return null;
    }

    public java.util.List<Cotizacion> listar(int status) {
        java.util.List<Cotizacion> l = new java.util.ArrayList<>();
        if (!abrir()) {
            return l;
        }
        try (PreparedStatement p = conexion.prepareStatement("SELECT * FROM cotizacion WHERE status=? ORDER BY idCotizacion DESC")) {
            p.setInt(1, status);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    l.add(new Cotizacion(
                            r.getInt("idCotizacion"),
                            r.getString("numCotizacion"),
                            r.getString("descripcion"),
                            r.getFloat("porcentaje"),
                            r.getFloat("precio"),
                            r.getInt("plazo"),
                            r.getDate("fecha"),
                            r.getInt("status")
                    ));
                }
            }
        } catch (SQLException e) {
            error = e.getMessage();
        } finally {
            cerrar();
        }
        return l;
    }
}