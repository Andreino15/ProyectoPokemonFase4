package vista;

import controlador.ControladorJuego;
import java.util.List;
import java.util.Scanner;
import modelo.Carta;
import modelo.Entrenador;
import modelo.EvolucionPokemon;
import modelo.Juego;
import modelo.Jugador;
import modelo.Pokemon;

public class VistaConsola implements VistaJuego {

    private ControladorJuego controlador;
    private Scanner lector;

    public VistaConsola() {
        lector = new Scanner(System.in);
    }

    public void setControlador(ControladorJuego controlador) {
        this.controlador = controlador;
    }

    public void iniciar() {
        System.out.println("---- SIMULADOR POKEMON ----");

        while (controlador.getJuego() == null) {
            System.out.println("1 - Nueva Partida");
            System.out.println("2 - Cargar Partida Guardada (.txt)");
            System.out.print("Elige una opcion: ");
            int inicio = leerEntero();

            if (inicio == 2) {
                System.out.print("Ruta del archivo de partida (ej: datos/partida_guardada.txt): ");
                String ruta = lector.nextLine();
                controlador.cargarPartidaDesdeArchivo(ruta);
            } else if (inicio == 1) {
                System.out.print("Nombre Jugador 1: ");
                String nombre1 = lector.nextLine();
                int mazo1 = pedirNumeroMazo(1);
                String rutaMazo1 = "";
                if (mazo1 == 3) {
                    System.out.print("Ruta del archivo de mazo J1 (ej: datos/mazo_ejemplo.txt): ");
                    rutaMazo1 = lector.nextLine();
                }

                System.out.print("Nombre Jugador 2: ");
                String nombre2 = lector.nextLine();
                int mazo2 = pedirNumeroMazo(2);
                String rutaMazo2 = "";
                if (mazo2 == 3) {
                    System.out.print("Ruta del archivo de mazo J2 (ej: datos/mazo_ejemplo.txt): ");
                    rutaMazo2 = lector.nextLine();
                }

                controlador.crearPartidaConArchivos(nombre1, mazo1, rutaMazo1, nombre2, mazo2, rutaMazo2);
            } else {
                mostrarError("Opcion no valida");
            }
        }

        buclePreparacion();
        bucleJuego();
    }

    private int pedirNumeroMazo(int numeroJugador) {
        int mazo = 0;
        while (mazo < 1 || mazo > 3) {
            System.out.println("Mazos disponibles Jugador " + numeroJugador + ":");
            System.out.println("1 - Mazo Fuego y Electrico");
            System.out.println("2 - Mazo Agua e Incoloro");
            System.out.println("3 - Cargar Mazo desde archivo (.txt)");
            System.out.print("Elige mazo (1-3): ");
            mazo = leerEntero();
        }
        return mazo;
    }

    private void buclePreparacion() {
        while (controlador.getFasePreparacion() > 0) {
            Jugador jugador = controlador.obtenerJugadorVisible();
            System.out.println("\n--- PREPARACION: " + jugador.getNombre() + " ---");
            mostrarMano(jugador);
            System.out.print("Elige el numero de carta de tu Pokemon basico: ");
            int indice = leerEntero() - 1;
            controlador.elegirPokemonInicial(indice);
        }
    }

    private void bucleJuego() {
        Juego juego = controlador.getJuego();

        while (!juego.partidaTerminada()) {

            Jugador actual = juego.getJugadorActivo();
            System.out.println("\n--- TURNO DE " + actual.getNombre() + " ---");
            System.out.println("1 - Bajar Pokemon a Banca");
            System.out.println("2 - Adjuntar Energia");
            System.out.println("3 - Evolucionar Pokemon");
            System.out.println("4 - Usar Carta Entrenador");
            System.out.println("5 - Retirar Pokemon Activo");
            System.out.println("6 - Atacar");
            System.out.println("7 - Terminar Turno");
            System.out.println("8 - Guardar Partida en archivo (.txt)");
            System.out.println("9 - Guardar Mazo actual en archivo (.txt)");
            System.out.print("Selecciona una opcion: ");

            int opcion = leerEntero();

            if (opcion == 1) {
                mostrarMano(actual);
                System.out.print("Numero de carta para bajar a banca: ");
                int indice = leerEntero() - 1;
                controlador.bajarPokemonABanca(indice);
            } else if (opcion == 2) {
                System.out.println("0 - Activo: " + actual.getPokemonActivo().getNombre());
                for (int i = 0; i < actual.getBanca().size(); i++) {
                    System.out.println((i + 1) + " - Banca " + (i + 1) + ": " + actual.getBanca().get(i).getNombre());
                }
                System.out.print("Elige para la energia: ");
                int destino = leerEntero();
                controlador.adjuntarEnergia(destino);
            } else if (opcion == 3) {
                mostrarMano(actual);
                System.out.print("Numero de carta Evolucion en tu mano: ");
                int indiceMano = leerEntero() - 1;
                System.out.println("0 - Activo: " + actual.getPokemonActivo().getNombre());
                for (int i = 0; i < actual.getBanca().size(); i++) {
                    System.out.println((i + 1) + " - Banca " + (i + 1) + ": " + actual.getBanca().get(i).getNombre());
                }
                System.out.print("Elige Pokemon a evolucionar: ");
                int destinoCampo = leerEntero();
                controlador.evolucionarPokemon(indiceMano, destinoCampo);
            } else if (opcion == 4) {
                mostrarMano(actual);
                System.out.print("Numero de carta Entrenador en tu mano: ");
                int indice = leerEntero() - 1;
                controlador.usarCartaEntrenador(indice);
            } else if (opcion == 5) {
                if (actual.getBanca().isEmpty()) {
                    mostrarError("No tienes Pokemon en la banca para realizar el cambio");
                } else {
                    for (int i = 0; i < actual.getBanca().size(); i++) {
                        Pokemon p = actual.getBanca().get(i);
                        System.out.println((i + 1) + " - " + p.getNombre() + " " + p.getPs() + "/" + p.getPsMaximos());
                    }
                    System.out.print("Elige Pokemon de banca que pasara a activo: ");
                    int indiceBanca = leerEntero() - 1;
                    controlador.retirarPokemon(indiceBanca);
                }
            } else if (opcion == 6) {
                Pokemon activo = actual.getPokemonActivo();
                System.out.println("1 - " + activo.getNombreAtaque1() + " Costo: " + activo.getCostoEnergia1() + " | Daño: " + activo.getDanoAtaque1());
                int maxAtaques = 1;
                if (activo.getNombreAtaque2() != null) {
                    maxAtaques = 2;
                    System.out.println("2 - " + activo.getNombreAtaque2() + " Costo: " + activo.getCostoEnergia2() + " | Daño: " + activo.getDanoAtaque2());
                }
                System.out.print("Elige numero de ataque: ");
                int ataque = leerEntero();
                if (ataque >= 1 && ataque <= maxAtaques) {
                    controlador.atacar(ataque);
                } else {
                    mostrarError("Ataque no valido");
                }
            } else if (opcion == 7) {
                controlador.terminarTurno();
            } else if (opcion == 8) {
                System.out.print("Ruta donde guardar la partida (ej: datos/partida_guardada.txt): ");
                String ruta = lector.nextLine();
                controlador.guardarPartidaEnArchivo(ruta);
            } else if (opcion == 9) {
                int numJugador = 1;
                if (actual == juego.getJugador2()) {
                    numJugador = 2;
                }
                System.out.print("Ruta donde guardar el mazo (ej: datos/mi_mazo.txt): ");
                String ruta = lector.nextLine();
                controlador.guardarMazoJugador(numJugador, ruta);
            } else {
                mostrarError("Opcion no valida");
            }
        }
    }

    public void actualizarEstado(Juego juego, int fasePreparacion) {
        Jugador j1 = juego.getJugador1();
        Jugador j2 = juego.getJugador2();
        Jugador visible = controlador.obtenerJugadorVisible();
        Jugador rival = controlador.obtenerRivalVisible();

        System.out.println("\n--------------------------------------------------");
        System.out.println("Puntos " + j1.getNombre() + ": " + j1.getRondasGanadas() + "/3 | Mazo: " + j1.getMazo().getCartas().size());
        System.out.println("Puntos " + j2.getNombre() + ": " + j2.getRondasGanadas() + "/3 | Mazo: " + j2.getMazo().getCartas().size());

        if (fasePreparacion == 0) {
            if (juego.energiaUsada()) {
                System.out.println("Energia del turno: Usada");
            } else {
                System.out.println("Energia del turno: Disponible");
            }
        }

        System.out.println("\n CAMPO RIVAL - " + rival.getNombre());
        System.out.println("Activo: " + describirPokemon(rival.getPokemonActivo()));
        for (int i = 0; i < rival.getBanca().size(); i++) {
            System.out.println("Banca " + (i + 1) + ": " + describirPokemon(rival.getBanca().get(i)));
        }

        System.out.println("\nTU CAMPO - " + visible.getNombre());
        System.out.println("Activo: " + describirPokemon(visible.getPokemonActivo()));
        for (int i = 0; i < visible.getBanca().size(); i++) {
            System.out.println("Banca " + (i + 1) + ": " + describirPokemon(visible.getBanca().get(i)));
        }

        mostrarMano(visible);
        System.out.println("--------------------------------------------------");
    }

    private void mostrarMano(Jugador jugador) {
        System.out.println("\nMano de " + jugador.getNombre() + ":");
        List<Carta> mano = jugador.getMano();
        for (int i = 0; i < mano.size(); i++) {
            Carta c = mano.get(i);
            if (c instanceof EvolucionPokemon) {
                EvolucionPokemon evo = (EvolucionPokemon) c;
                System.out.println((i + 1) + ". " + evo.getNombre() + " | " + evo.getEtapa() + " - " + evo.getTipo() + " | De: " + evo.getEvolucionaDe() + " | PS: " + evo.getPsMaximos());
            } else if (c instanceof Pokemon) {
                Pokemon p = (Pokemon) c;
                System.out.println((i + 1) + ". " + p.getNombre() + " Basico - " + p.getTipo() + " | PS: " + p.getPsMaximos());
            } else if (c instanceof Entrenador) {
                Entrenador e = (Entrenador) c;
                System.out.println((i + 1) + ". " + e.getNombre() + " Entrenador - " + e.getTipo());
            }
        }
    }

    private String describirPokemon(Pokemon p) {
        if (p == null) {
            return "Sin Pokemon";
        }
        String etapa = "Basico";
        if (p.getEtapa() != null) {
            etapa = p.getEtapa();
        }
        return p.getNombre() + " | " + etapa + " | Tipo: " + p.getTipo()
            + " | PS: " + p.getPs() + "/" + p.getPsMaximos()
            + " | Energias: " + p.getEnergias()
            + " | Retirada: " + p.getCostoRetiradaActual();
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje) {
        System.out.println("[ERROR] " + mensaje);
    }

    public void pedirReemplazoRival(Juego juego) {
        Jugador rival = juego.getJugadorRival();
        if (rival.getBanca().isEmpty()) {
            return;
        }
        System.out.println("\n--- REEMPLAZO " + rival.getNombre() + "---");
        for (int i = 0; i < rival.getBanca().size(); i++) {
            Pokemon p = rival.getBanca().get(i);
            System.out.println((i + 1) + " - " + p.getNombre() + " | " + p.getPs() + "/" + p.getPsMaximos() + " PS");
        }
        System.out.print("Elige el Pokemon de tu banca que pasara a activo: ");
        int indice = leerEntero() - 1;
        controlador.reemplazarPokemonDebilitado(indice);
    }

    public void anunciarGanador(String ganador, String detalle) {
        System.out.println("\n-------------------------------------");
        System.out.println("FIN DE LA PARTIDA");
        System.out.println("Felicidades " + ganador);
        System.out.println(detalle);
    }

    private int leerEntero() {
        while (!lector.hasNextInt()) {
            lector.nextLine();
            System.out.print("Ingresa un numero valido: ");
        }
        int numero = lector.nextInt();
        lector.nextLine();
        return numero;
    }
}