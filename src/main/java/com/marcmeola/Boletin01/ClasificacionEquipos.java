package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase que genera la clasificación general por equipos.
 * Calcula el tiempo total de cada equipo sumando los tiempos
 * de los tres mejores ciclistas por equipo en cada etapa.
 *
 * @author Marc
 */
public class ClasificacionEquipos {

    /**
     * Obtiene la clasificación general por equipos.
     *
     * @param db instancia de {@link DataSource} utilizada para la conexión con la base de datos.
     * @return una cadena con los resultados formateados en tabla.
     * @throws SQLException si ocurre un error durante la ejecución de la consulta SQL.
     */
    public static String clasificacionEquipos(DataSource db) throws SQLException {
        StringBuilder resultado = new StringBuilder();

        // Consulta SQL más simple (sin CTE)
        String sql = """
                SELECT 
                    e.nombre AS equipo,
                    SUM(EXTRACT(EPOCH FROM r.tiempo)) AS total_segundos
                FROM resultados_etapa r
                JOIN ciclistas c ON r.id_ciclista = c.id_ciclista
                JOIN equipos e ON c.id_equipo = e.id_equipo
                WHERE (r.id_ciclista, r.id_etapa) IN (
                    SELECT r2.id_ciclista, r2.id_etapa
                    FROM resultados_etapa r2
                    JOIN ciclistas c2 ON r2.id_ciclista = c2.id_ciclista
                    WHERE c2.id_equipo = c.id_equipo
                      AND r2.id_etapa = r.id_etapa
                    ORDER BY r2.tiempo ASC
                    LIMIT 3
                )
                GROUP BY e.nombre
                ORDER BY total_segundos ASC
                """;

        TextTable table = new TextTable("Posición", "Equipo", "Tiempo total (hh:mm:ss)");
        int posicion = 1;
        boolean hayDatos = false;

        // Ejecución de la consulta
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hayDatos = true;

                String equipo = rs.getString("equipo");
                long totalSeg = rs.getLong("total_segundos");
                String tiempoFormateado = formatearTiempo(totalSeg);

                table.addRow(
                        String.valueOf(posicion++),
                        equipo,
                        tiempoFormateado
                );
            }
        }

        // Resultado final
        if (!hayDatos) {
            return "No hay datos de clasificación por equipos.";
        }

        resultado.append(table);
        return resultado.toString();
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
