package controlador;

import modelo.ArchivoJuegoException;
import modelo.GestorArchivos;
import modelo.Juego;
import modelo.JugadaInvalidaException;
import modelo.Jugador;
import modelo.Mazo;
import modelo.MazoInvalidoException;
import vista.VistaJuego;

public class ControladorJuego {

    private Juego juego;
    private VistaJuego vista;
    private int fasePreparacion;

    public ControladorJuego(VistaJuego vista) {
        this.vista = vista;
        this.vista.setControlador(this);
        this.fasePreparacion = 1;
    }

    public void iniciarAplicacion() {
        vista.iniciar();
    }

    public void crearPartida(String nombre1, int mazo1, String nombre2, int mazo2) {
        if (nombre1 == null || nombre1.trim().isEmpty() || nombre2 == null || nombre2.trim().isEmpty()) {
            vista.mostrarError("Debes ingresar el nombre de ambos jugadores para comenzar");
            return;
        }
        if (nombre1.trim().equalsIgnoreCase(nombre2.trim())) {
            vista.mostrarError("Los dos jugadores deben tener nombres diferentes");
            return;
        }

        juego = new Juego(nombre1.trim(), mazo1, nombre2.trim(), mazo2);
        fasePreparacion = 1;

        vista.mostrarMensaje("Preparando la Batalla");
        vista.mostrarMensaje(juego.getJugador1().getNombre() + " debes seleccionar un pokemon de la mano para jugar");
        vista.actualizarEstado(juego, fasePreparacion);
    }

    public void crearPartidaConArchivos(String nombre1, int opcionMazo1, String rutaMazo1,
                                        String nombre2, int opcionMazo2, String rutaMazo2) {
        if (nombre1 == null || nombre1.trim().isEmpty() || nombre2 == null || nombre2.trim().isEmpty()) {
            vista.mostrarError("Debes ingresar el nombre de ambos jugadores para comenzar");
            return;
        }
        if (nombre1.trim().equalsIgnoreCase(nombre2.trim())) {
            vista.mostrarError("Los dos jugadores deben tener nombres diferentes");
            return;
        }

        try {
            Mazo mazoJ1;
            if (opcionMazo1 == 3) {
                mazoJ1 = GestorArchivos.cargarMazo(rutaMazo1);
            } else {
                mazoJ1 = new Mazo(opcionMazo1);
            }

            Mazo mazoJ2;
            if (opcionMazo2 == 3) {
                mazoJ2 = GestorArchivos.cargarMazo(rutaMazo2);
            } else {
                mazoJ2 = new Mazo(opcionMazo2);
            }

            juego = new Juego(nombre1.trim(), mazoJ1, nombre2.trim(), mazoJ2);
            fasePreparacion = 1;

            vista.mostrarMensaje("Preparando la Batalla");
            vista.mostrarMensaje(juego.getJugador1().getNombre() + " debes seleccionar un pokemon de la mano para jugar");
            vista.actualizarEstado(juego, fasePreparacion);

        } catch (ArchivoJuegoException e) {
            vista.mostrarError("Error de archivo de mazo: " + e.getMessage());
        } catch (MazoInvalidoException e) {
            vista.mostrarError("Mazo invalido: " + e.getMessage());
        }
    }

    public void guardarMazoJugador(int numeroJugador, String rutaArchivo) {
        if (juego == null) {
            vista.mostrarError("No hay una partida iniciada");
            return;
        }
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            vista.mostrarError("Debes indicar la ruta del archivo para guardar el mazo");
            return;
        }

        Jugador jugador = juego.getJugador1();
        if (numeroJugador == 2) {
            jugador = juego.getJugador2();
        }

        try {
            GestorArchivos.guardarMazo(jugador.getMazo(), rutaArchivo.trim());
            vista.mostrarMensaje("Mazo de " + jugador.getNombre() + " guardado en: " + rutaArchivo.trim());
        } catch (ArchivoJuegoException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void guardarPartidaEnArchivo(String rutaArchivo) {
        if (juego == null) {
            vista.mostrarError("No hay una partida activa para guardar");
            return;
        }
        if (fasePreparacion > 0) {
            vista.mostrarError("Termina la fase de preparacion antes de guardar la partida");
            return;
        }
        if (juego.esperandoReemplazo()) {
            vista.mostrarError("Elige primero el Pokemon de reemplazo antes de guardar");
            return;
        }
        if (juego.partidaTerminada()) {
            vista.mostrarError("No se puede guardar una partida que ya termino");
            return;
        }
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            vista.mostrarError("Debes indicar la ruta del archivo para guardar la partida");
            return;
        }

        try {
            GestorArchivos.guardarPartida(juego, rutaArchivo.trim());
            vista.mostrarMensaje("Partida guardada correctamente en: " + rutaArchivo.trim());
        } catch (ArchivoJuegoException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public boolean cargarPartidaDesdeArchivo(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            vista.mostrarError("Debes indicar la ruta del archivo de partida");
            return false;
        }

        try {
            Juego partidaCargada = GestorArchivos.cargarPartida(rutaArchivo.trim());
            this.juego = partidaCargada;
            this.fasePreparacion = 0;

            vista.mostrarMensaje("Partida cargada correctamente desde: " + rutaArchivo.trim());
            vista.mostrarMensaje("Turno de " + juego.getJugadorActivo().getNombre());
            vista.actualizarEstado(juego, fasePreparacion);
            return true;
        } catch (ArchivoJuegoException e) {
            vista.mostrarError("No se pudo cargar la partida: " + e.getMessage());
            return false;
        }
    }

    public Juego getJuego() {
        return juego;
    }

    public int getFasePreparacion() {
        return fasePreparacion;
    }

    public Jugador obtenerJugadorVisible() {
        if (fasePreparacion == 1) {
            return juego.getJugador1();
        }
        if (fasePreparacion == 2) {
            return juego.getJugador2();
        }
        if (juego.esperandoReemplazo()) {
            return juego.getJugadorRival();
        }
        return juego.getJugadorActivo();
    }

    public Jugador obtenerRivalVisible() {
        if (fasePreparacion == 1) {
            return juego.getJugador2();
        }
        if (fasePreparacion == 2) {
            return juego.getJugador1();
        }
        if (juego.esperandoReemplazo()) {
            return juego.getJugadorActivo();
        }
        return juego.getJugadorRival();
    }

    public boolean elegirPokemonInicial(int indiceMano) {
        if (indiceMano < 0) {
            vista.mostrarError("Primero selecciona un Pokemon basico de tu mano");
            return false;
        }

        Jugador jugadorActual = obtenerJugadorVisible();
        try {
            String resultado = juego.elegirPokemonInicial(jugadorActual, indiceMano);
            vista.mostrarMensaje(resultado);

            if (fasePreparacion == 1) {
                fasePreparacion = 2;
                vista.mostrarMensaje(juego.getJugador2().getNombre() + " debe seleccionar su Pokemon activo inicial");
                vista.actualizarEstado(juego, fasePreparacion);
                return true;
            } else if (fasePreparacion == 2) {
                fasePreparacion = 0;
                String inicio = juego.iniciarPrimerTurno();
                vista.mostrarMensaje(inicio);
                vista.actualizarEstado(juego, fasePreparacion);
                return true;
            }
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
        return false;
    }

    public void bajarPokemonABanca(int indiceMano) {
        if (indiceMano < 0) {
            vista.mostrarError("Selecciona primero un Pokemon basico de tu mano");
            return;
        }
        try {
            String resultado = juego.bajarPokemonABanca(indiceMano);
            vista.mostrarMensaje(resultado);
            vista.actualizarEstado(juego, fasePreparacion);
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void adjuntarEnergia(int opcionDestino) {
        try {
            String resultado = juego.adjuntarEnergia(opcionDestino);
            vista.mostrarMensaje(resultado);
            vista.actualizarEstado(juego, fasePreparacion);
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void evolucionarPokemon(int indiceMano, int destino) {
        if (indiceMano < 0) {
            vista.mostrarError("Selecciona primero una carta de evolucion de tu mano");
            return;
        }
        try {
            String resultado = juego.evolucionarPokemon(indiceMano, destino);
            vista.mostrarMensaje(resultado);
            vista.actualizarEstado(juego, fasePreparacion);
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void usarCartaEntrenador(int indiceMano) {
        if (indiceMano < 0) {
            vista.mostrarError("Selecciona primero una carta de Entrenador de tu mano");
            return;
        }
        try {
            String resultado = juego.jugarEntrenador(indiceMano);
            vista.mostrarMensaje(resultado);
            vista.actualizarEstado(juego, fasePreparacion);
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void retirarPokemon(int indiceBanca) {
        try {
            String resultado = juego.retirarPokemon(indiceBanca);
            vista.mostrarMensaje(resultado);
            vista.actualizarEstado(juego, fasePreparacion);
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public boolean atacar(int numeroAtaque) {
        try {
            String resultado = juego.atacar(numeroAtaque);
            vista.mostrarMensaje(resultado);

            if (juego.partidaTerminada()) {
                vista.actualizarEstado(juego, fasePreparacion);
                vista.anunciarGanador(juego.getGanador(), juego.getMensajeFinPartida());
                return true;
            }

            if (juego.esperandoReemplazo()) {
                vista.mostrarMensaje("El rival debe elegir un Pokemon de su banca para continuar");
                vista.actualizarEstado(juego, fasePreparacion);
                vista.pedirReemplazoRival(juego);
                return true;
            }

            vista.actualizarEstado(juego, fasePreparacion);
            return true;
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
            return false;
        }
    }

    public void reemplazarPokemonDebilitado(int indiceBancaRival) {
        try {
            String resultado = juego.elegirReemplazoRival(indiceBancaRival);
            vista.mostrarMensaje(resultado);
            vista.actualizarEstado(juego, fasePreparacion);
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void terminarTurno() {
        try {
            String resultado = juego.terminarTurno();
            vista.mostrarMensaje(resultado);
            vista.actualizarEstado(juego, fasePreparacion);
        } catch (JugadaInvalidaException e) {
            vista.mostrarError(e.getMessage());
        }
    }
}