package com.marcmeola.Boletin01.main;

import java.util.Scanner;

/**
 * Clase que gestiona el menú principal del programa.
 * Muestra las opciones disponibles y devuelve la selección del usuario.
 *
 * @author Marc
 */
public class Menu {

    /**
     * Muestra el menú principal por consola y devuelve la opción elegida.
     *
     * @return número entero con la opción seleccionada.
     */
    public static int mostrarMenu() {
        Scanner sc = new Scanner(System.in);

        System.out.println("\n=== VUELTA ATLÁNTICA ===");
        System.out.println("1. Listar equipos");
        System.out.println("2. Ciclistas por equipo");
        System.out.println("3. Listar etapas");
        System.out.println("4. Velocidad media de un ciclista");
        System.out.println("5. Clasificación de etapa");
        System.out.println("6. Clasificación de la montaña");
        System.out.println("7. Clasificación de la regularidad");
        System.out.println("8. Clasificación general");
        System.out.println("9. Clasificación por equipos");
        System.out.println("0. Salir");
        System.out.print("Selecciona una opción: ");

        return sc.nextInt();
    }
}
