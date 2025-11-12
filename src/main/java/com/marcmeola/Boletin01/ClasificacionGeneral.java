package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase que genera la clasificación general de los ciclistas.
 *
 * Calcula el tiempo total acumulado de cada ciclista sumando sus resultados
 * en las etapas y lo muestra ordenado de menor a mayor tiempo total.
 *
 * @author Marc
 */
public class ClasificacionGeneral {

    /**
     * Obtiene y muestra la clasificación general de los ciclistas.
     *
     * @param db instancia de {@link DataSource} utilizada para la conexión con la base de datos.
     * @return una cadena con los resultados formateados en tabla.
     * @throws SQLException si ocurre un error durante la ejecución de la consulta SQL.
     */
    public static String clasificacionGeneral(DataSource db) throws SQLException {

        // Consulta SQL: tiempo total por ciclista
        String sql = """
                SELECT 
                    c.nombre AS ciclista,
                    e.nombre AS equipo,
                    SUM(EXTRACT(EPOCH FROM r.tiempo)) AS total_segundos
                FROM resultados_etapa r
                JOIN ciclistas c ON r.id_ciclista = c.id_ciclista
                JOIN equipos e   ON c.id_equipo = e.id_equipo
                GROUP BY c.nombre, e.nombre
                ORDER BY total_segundos
                """;

        TextTable tabla = new TextTable("Posición", "Ciclista", "Equipo", "Tiempo total");
        int posicion = 1;
        boolean hayDatos = false;

        // Ejecución de la consulta
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hayDatos = true;

                String ciclista = rs.getString("ciclista");
                String equipo = rs.getString("equipo");
                long seg = rs.getLong("total_segundos");
                String tiempo = formatearTiempo(seg);

                tabla.addRow(String.valueOf(posicion++), ciclista, equipo, tiempo);
            }
        }

        // Resultado final
        if (!hayDatos) {
            return "No hay resultados registrados en la clasificación general.";
        }

        return tabla.toString();
    }

    /**
     * Convierte una cantidad de segundos en formato HH:mm:ss.
     *
     * @param segundos total de segundos a convertir.
     * @return una cadena con el formato de tiempo HH:mm:ss.
     */
    private static String formatearTiempo(long segundos) {
        long horas = segundos / 3600;
        long minutos = (segundos % 3600) / 60;
        long seg = segundos % 60;
        return String.format("%02d:%02d:%02d", horas, minutos, seg);
    }
}
