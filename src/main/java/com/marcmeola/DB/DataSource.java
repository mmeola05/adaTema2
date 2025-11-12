package com.marcmeola.DB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase de conexión a base de datos.
 * Gestiona la creación de la conexión según el tipo de driver seleccionado.
 *
 * @author Marc
 */
public class DataSource {

    private final String url;
    private final String user;
    private final String password;

    /**
     * Enumeración de tipos de driver soportados.
     */
    public enum Driver {
        MYSQL, POSTGRESQL;

        @Override
        public String toString() {
            return name().toLowerCase();
        }
    }

    /**
     * Constructor del DataSource.
     *
     * @param driver   tipo de driver JDBC.
     * @param host     dirección del servidor.
     * @param port     puerto del servidor.
     * @param database nombre de la base de datos.
     * @param user     usuario de la base de datos.
     * @param password contraseña del usuario.
     */
    public DataSource(Driver driver, String host, int port, String database, String user, String password) {
        this.url = "jdbc:" + driver + "://" + host + ":" + port + "/" + database;
        this.user = user;
        this.password = password;
    }

    /**
     * Obtiene una conexión JDBC.
     *
     * @return objeto {@link Connection} conectado a la base de datos.
     * @throws SQLException si ocurre un error al establecer la conexión.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
