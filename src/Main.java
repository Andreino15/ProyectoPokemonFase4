import controlador.ControladorJuego;
import vista.VistaConsola;
import vista.VistaJuego;
import vista.VistaVentana;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner lector = new Scanner(System.in);
        int opcion = 0;

        while (opcion != 1 && opcion != 2) {
            System.out.println("Selecciona el modo de juego:");
            System.out.println("1 - Consola");
            System.out.println("2 - Interfaz Grafica");
            System.out.print("Opcion: ");

            if (lector.hasNextInt()) {
                opcion = lector.nextInt();
                lector.nextLine();
                if (opcion != 1 && opcion != 2) {
                    System.out.println("Opcion invalida");
                }
            } else {
                lector.nextLine();
                System.out.println("Opcion invalida");
            }
        }

        VistaJuego vista;
        if (opcion == 1) {
            vista = new VistaConsola();
        } else {
            vista = new VistaVentana();
        }

        ControladorJuego controlador = new ControladorJuego(vista);
        controlador.iniciarAplicacion();
    }
}