package com.marcmeola.Boletin01;

import com.marcmeola.DB.DataSource;
import com.marcmeola.lib.TextTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Clase que permite listar los ciclistas por equipo.
 * Ofrece una versión interactiva (con Scanner) y otra reutilizable
 * que recibe el ID del equipo directamente.
 *
 * @author Marc
 */
public class ListarPorEquipo {

    /**
     * Solicita al usuario el ID del equipo y muestra los ciclistas correspondientes.
     *
     * @param db instancia de {@link DataSource} para la conexión a la base de datos.
     * @param sc objeto {@link Scanner} para la lectura de datos del usuario.
     * @return una cadena con los resultados formateados en tabla.
     * @throws SQLException si ocurre un error al ejecutar la consulta SQL.
     */
    public static String ciclistasPorEquipo(DataSource db, Scanner sc) throws SQLException {
        System.out.print("Introduce el ID del equipo (0 = todos): ");
        int id = sc.nextInt();
        sc.nextLine();

        return ciclistasPorEquipo(db, id);
    }

    /**
     * Versión reutilizable del método que lista los ciclistas de un equipo concreto.
     * Si el ID del equipo es 0, lista todos los ciclistas.
     *
     * @param db       instancia de {@link DataSource} para la conexión.
     * @param idEquipo ID del equipo (0 para todos).
     * @return una cadena con los resultados formateados en tabla.
     * @throws SQLException si ocurre un error en la consulta SQL.
     */
    public static String ciclistasPorEquipo(DataSource db, int idEquipo) throws SQLException {
        String sql = """
                SELECT
                    e.nombre AS equipo,
                    c.id_ciclista,
                    c.nombre,
                    c.pais,
                    c.fecha_nac
                FROM ciclistas c
                JOIN equipos e ON c.id_equipo = e.id_equipo
                WHERE (? = 0 OR e.id_equipo = ?)
                ORDER BY e.nombre, c.nombre
                """;

        TextTable table = new TextTable("Equipo", "ID", "Nombre", "País", "Fecha Nac.");

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEquipo);
            ps.setInt(2, idEquipo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    table.addRow(
                            rs.getString("equipo"),
                            String.valueOf(rs.getInt("id_ciclista")),
                            rs.getString("nombre"),
                            rs.getString("pais"),
                            String.valueOf(rs.getDate("fecha_nac"))
                    );
                }
            }
        }

        return table.toString();
    }
}
