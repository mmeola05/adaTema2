package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase que gestiona el listado de etapas y un resumen por tipo.
 *
 * Muestra una tabla con todas las etapas y, al final, un resumen agrupado
 * por tipo de etapa con su cantidad y distancia total.
 *
 * @author Marc
 */
public class ListarEtapas {

    /**
     * Lista todas las etapas de la base de datos y muestra un resumen agrupado por tipo.
     *
     * @param db instancia de {@link DataSource} para la conexión a la base de datos.
     * @return cadena con los resultados formateados en tablas.
     * @throws SQLException si ocurre un error durante las consultas SQL.
     */
    public static String listarEtapas(DataSource db) throws SQLException {
        StringBuilder resultado = new StringBuilder();

        // Consulta principal de etapas
        String sql1 = """
                SELECT 
                    id_etapa,
                    tipo,
                    fecha,
                    salida,
                    llegada,
                    distancia_km
                FROM etapas
                ORDER BY id_etapa
                """;

        TextTable tabla1 = new TextTable("ID", "Tipo", "Fecha", "Salida", "Llegada", "Km");

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql1);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tabla1.addRow(
                        String.valueOf(rs.getInt("id_etapa")),
                        rs.getString("tipo"),
                        String.valueOf(rs.getDate("fecha")),
                        rs.getString("salida"),
                        rs.getString("llegada"),
                        String.valueOf(rs.getInt("distancia_km"))
                );
            }
        }

        resultado.append(tabla1).append("\n");

        // Consulta de resumen por tipo
        String sql2 = """
                SELECT 
                    tipo,
                    COUNT(*) AS cantidad,
                    SUM(distancia_km) AS total_km
                FROM etapas
                GROUP BY tipo
                ORDER BY tipo
                """;

        TextTable tabla2 = new TextTable("Tipo", "Cantidad", "Total Km");

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql2);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tabla2.addRow(
                        rs.getString("tipo"),
                        String.valueOf(rs.getInt("cantidad")),
                        String.valueOf(rs.getInt("total_km"))
                );
            }
        }

        resultado.append(tabla2);

        return resultado.toString();
    }
}
