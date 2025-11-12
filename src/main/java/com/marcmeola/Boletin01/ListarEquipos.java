package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase que gestiona la consulta y listado de los equipos registrados.
 * Devuelve una tabla con el ID, nombre y país de cada equipo.
 *
 * @author Marc
 */
public class ListarEquipos {

    /**
     * Lista todos los equipos registrados en la base de datos.
     *
     * @param db instancia de {@link DataSource} para la conexión.
     * @return una cadena con los resultados formateados en tabla.
     * @throws SQLException si ocurre un error en la consulta SQL.
     */
    public static String listar(DataSource db) throws SQLException {
        String sql = "SELECT id_equipo, nombre, pais FROM equipos ORDER BY id_equipo";
        TextTable table = new TextTable("ID", "Nombre", "País");

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                table.addRow(
                        String.valueOf(rs.getInt("id_equipo")),
                        rs.getString("nombre"),
                        rs.getString("pais")
                );
            }
        }

        return table.toString();
    }
}
