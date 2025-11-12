package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Scanner;

/**
 * Clase que calcula la velocidad media de un ciclista a partir de los
 * resultados de las etapas registradas en la base de datos.
 *
 * Solicita el ID del equipo y del ciclista, muestra sus etapas y calcula
 * la velocidad media total (km/h).
 *
 * @author Marc
 */
public class VelocidadMedia {

    /**
     * Calcula y muestra la velocidad media de un ciclista seleccionado.
     *
     * @param db instancia de {@link DataSource} para conexión a la base de datos.
     * @param sc objeto {@link Scanner} para leer los datos del usuario.
     * @return cadena con una tabla que muestra distancia total, tiempo total y velocidad media.
     * @throws SQLException si ocurre un error durante la consulta SQL.
     */
    public static String velocidadMedia(DataSource db, Scanner sc) throws SQLException {
        StringBuilder resultado = new StringBuilder();

        // 1️Selección del equipo
        System.out.println(ListarEquipos.listar(db));
        System.out.print("Introduce el ID del equipo: ");
        int idEquipo = sc.nextInt();
        sc.nextLine();

        // Selección del ciclista
        System.out.println(ListarPorEquipo.ciclistasPorEquipo(db, idEquipo));
        System.out.print("Introduce el ID del ciclista: ");
        int idCiclista = sc.nextInt();
        sc.nextLine();

        // Consulta SQL para obtener tiempos y distancias
        String sql = """
                SELECT 
                    c.nombre AS ciclista,
                    e.distancia_km,
                    r.tiempo
                FROM resultados_etapa r
                JOIN etapas e ON r.id_etapa = e.id_etapa
                JOIN ciclistas c ON r.id_ciclista = c.id_ciclista
                WHERE r.id_ciclista = ?
                """;

        double totalKm = 0;
        double totalSeg = 0;
        String ciclistaNombre = null;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCiclista);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ciclistaNombre = rs.getString("ciclista");
                    totalKm += rs.getDouble("distancia_km");

                    String tiempo = rs.getString("tiempo");
                    totalSeg += convertirATotalSegundos(tiempo);
                }
            }
        }

        // Cálculo de velocidad media
        if (totalSeg == 0) {
            return "No hay registros de tiempo para este ciclista.";
        }

        double velMedia = totalKm / (totalSeg / 3600.0);

        TextTable table = new TextTable("Ciclista", "Total Km", "Tiempo (s)", "Vel. Media (km/h)");
        table.addRow(
                ciclistaNombre,
                String.format("%.1f", totalKm),
                String.format("%.0f", totalSeg),
                String.format("%.2f", velMedia)
        );

        resultado.append(table);
        return resultado.toString();
    }

    /**
     * Convierte una cadena de tiempo con formato HH:mm:ss a segundos totales.
     *
     * @param tiempo cadena con el formato de hora (HH:mm:ss).
     * @return número total de segundos; devuelve 0 si el formato no es válido.
     */
    private static long convertirATotalSegundos(String tiempo) {
        try {
            LocalTime t = LocalTime.parse(tiempo);
            return Duration.between(LocalTime.MIDNIGHT, t).getSeconds();
        } catch (Exception e) {
            return 0;
        }
    }
}
