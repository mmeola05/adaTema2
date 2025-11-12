package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Clase que genera la clasificación de una etapa específica.
 * Muestra la posición de cada ciclista, su equipo y el tiempo registrado.
 *
 * @author Marc
 */
public class ClasificacionEtapa {

    /**
     * Muestra la clasificación de una etapa, ordenada por tiempo ascendente.
     *
     * @param db instancia de {@link DataSource} para la conexión a la base de datos.
     * @param sc objeto {@link Scanner} para leer los datos introducidos por el usuario.
     * @return cadena con la clasificación formateada en una tabla.
     * @throws SQLException si ocurre un error durante la ejecución de la consulta SQL.
     */
    public static String clasificacionEtapa(DataSource db, Scanner sc) throws SQLException {
        StringBuilder resultado = new StringBuilder();

        // Mostrar etapas disponibles
        System.out.println(ListarEtapas.listarEtapas(db));

        System.out.print("Introduce el ID de la etapa: ");
        int idEtapa = sc.nextInt();
        sc.nextLine();

        // Consulta SQL para la clasificación
        String sql = """
                SELECT 
                    c.nombre AS ciclista,
                    e2.nombre AS equipo,
                    r.tiempo
                FROM resultados_etapa r
                JOIN ciclistas c ON r.id_ciclista = c.id_ciclista
                JOIN equipos e2 ON c.id_equipo = e2.id_equipo
                WHERE r.id_etapa = ?
                ORDER BY r.tiempo ASC
                """;

        TextTable table = new TextTable("Posición", "Ciclista", "Equipo", "Tiempo");
        int posicion = 1;
        boolean hayDatos = false;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEtapa);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hayDatos = true;

                    table.addRow(
                            String.valueOf(posicion++),
                            rs.getString("ciclista"),
                            rs.getString("equipo"),
                            rs.getString("tiempo")
                    );
                }
            }
        }

        if (!hayDatos) {
            return "No hay resultados registrados para esta etapa.";
        }

        resultado.append("\n").append(table);

        return resultado.toString();
    }
}
