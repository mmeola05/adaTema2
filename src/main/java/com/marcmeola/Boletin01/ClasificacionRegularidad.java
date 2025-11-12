package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase que genera la clasificación de la regularidad.
 * Combina los puntos obtenidos por sprints y metas intermedias para calcular
 * la puntuación total de cada ciclista.
 *
 * @author Marc
 */
public class ClasificacionRegularidad {

    /**
     * Obtiene y muestra la clasificación de la regularidad.
     *
     * @param db instancia de {@link DataSource} utilizada para la conexión con la base de datos.
     * @return una cadena con los resultados formateados en tabla.
     * @throws SQLException si ocurre un error durante la ejecución de la consulta SQL.
     */
    public static String clasificacionRegularidad(DataSource db) throws SQLException {
        StringBuilder resultado = new StringBuilder();

        // Consulta SQL: cálculo de puntos totales
        String sql = """
                SELECT 
                    c.nombre AS ciclista,
                    e.nombre AS equipo,
                    (
                        (SELECT SUM(puntos) FROM resultados_sprint rs WHERE rs.id_ciclista = c.id_ciclista)
                        +
                        (SELECT SUM(puntos) FROM puntos_meta rm WHERE rm.id_ciclista = c.id_ciclista)
                    ) AS puntos_totales
                FROM ciclistas c
                JOIN equipos e ON c.id_equipo = e.id_equipo
                ORDER BY puntos_totales DESC NULLS LAST, c.nombre
                """;

        TextTable table = new TextTable("Posición", "Ciclista", "Equipo", "Puntos Totales");
        int posicion = 1;
        boolean hayDatos = false;

        // Ejecución de la consulta
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hayDatos = true;
                table.addRow(
                        String.valueOf(posicion++),
                        rs.getString("ciclista"),
                        rs.getString("equipo"),
                        String.valueOf(rs.getInt("puntos_totales"))
                );
            }
        }

        // Resultado final
        if (!hayDatos) {
            return "No hay resultados de regularidad registrados.";
        }

        resultado.append(table);
        return resultado.toString();
    }
}
