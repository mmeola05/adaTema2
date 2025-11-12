package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase que genera la clasificación de la montaña.
 * Muestra el ranking de ciclistas según los puntos obtenidos en los puertos.
 *
 * Los resultados se ordenan de mayor a menor número de puntos totales.
 *
 * @author Marc
 */
public class ClasificacionMontana {

    /**
     * Obtiene y muestra la clasificación de la montaña.
     *
     * @param db instancia de {@link DataSource} utilizada para la conexión con la base de datos.
     * @return una cadena con los resultados formateados en tabla.
     * @throws SQLException si ocurre un error durante la ejecución de la consulta SQL.
     */
    public static String clasificacionMontana(DataSource db) throws SQLException {
        StringBuilder resultado = new StringBuilder();

        // Consulta SQL: Ranking de puntos
        String sql = """
                SELECT 
                    c.nombre AS ciclista,
                    e.nombre AS equipo,
                    SUM(rp.puntos) AS puntos_totales
                FROM resultados_puerto rp
                JOIN ciclistas c ON rp.id_ciclista = c.id_ciclista
                JOIN equipos e   ON c.id_equipo = e.id_equipo
                GROUP BY c.nombre, e.nombre
                ORDER BY puntos_totales DESC, c.nombre
                """;

        TextTable table = new TextTable("Posición", "Ciclista", "Equipo", "Puntos totales");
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
            return "No hay resultados de montaña registrados.";
        }

        resultado.append(table);
        return resultado.toString();
    }
}
