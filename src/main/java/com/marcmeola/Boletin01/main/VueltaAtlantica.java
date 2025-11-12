package com.marcmeola.Boletin01.main;

import com.marcmeola.Boletin01.*;
import com.marcmeola.DB.DataSource;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Clase principal de la aplicación Vuelta Atlántica.
 * Controla el flujo del programa y muestra el menú principal.
 *
 * @author Marc
 */
public class VueltaAtlantica {

    /**
     * Método principal que inicia la aplicación.
     *
     * @param args argumentos de línea de comandos.
     * @throws SQLException si ocurre un error al conectar con la base de datos.
     */
    public static void main(String[] args) throws SQLException {
        DataSource db = new DataSource(
                DataSource.Driver.POSTGRESQL,
                "localhost", 5432,
                "ciclismo", "root", "test"
        );

        Scanner sc = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            int option = Menu.mostrarMenu();

            switch (option) {
                case 0:
                    exit = true;
                    System.out.println("Saliendo del programa...");
                    break;

                case 1:
                    System.out.println(ListarEquipos.listar(db));
                    break;

                case 2:
                    System.out.println(ListarPorEquipo.ciclistasPorEquipo(db, sc));
                    break;

                case 3:
                    System.out.println(ListarEtapas.listarEtapas(db));
                    break;

                case 4:
                    System.out.println(VelocidadMedia.velocidadMedia(db, sc));
                    break;

                case 5:
                    System.out.println(ClasificacionEtapa.clasificacionEtapa(db, sc));
                    break;

                case 6:
                    System.out.println(ClasificacionMontana.clasificacionMontana(db));
                    break;

                case 7:
                    System.out.println(ClasificacionRegularidad.clasificacionRegularidad(db));
                    break;

                case 8:
                    System.out.println(ClasificacionGeneral.clasificacionGeneral(db));
                    break;

                case 9:
                    System.out.println(ClasificacionEquipos.clasificacionEquipos(db));
                    break;

                default:
                    System.out.println("Opción no válida. Intenta de nuevo.");
                    break;
            }
        }

        sc.close();
    }
}
