package controlador;

import modelo.Juego;
import modelo.Jugador;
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
        String resultado = juego.elegirPokemonInicial(jugadorActual, indiceMano);
        vista.mostrarMensaje(resultado);

        if (jugadorActual.getPokemonActivo() != null) {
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
        } else {
            vista.mostrarError(resultado);
        }
        return false;
    }

    public void bajarPokemonABanca(int indiceMano) {
        if (indiceMano < 0) {
            vista.mostrarError("Selecciona primero un Pokemon basico de tu mano");
            return;
        }
        String resultado = juego.bajarPokemonABanca(indiceMano);
        vista.mostrarMensaje(resultado);
        vista.actualizarEstado(juego, fasePreparacion);
    }

    public void adjuntarEnergia(int opcionDestino) {
        if (juego.energiaUsada()) {
            vista.mostrarError("Ya adjuntaste tu energia disponible en este turno");
            return;
        }
        String resultado = juego.adjuntarEnergia(opcionDestino);
        vista.mostrarMensaje(resultado);
        vista.actualizarEstado(juego, fasePreparacion);
    }

    public void evolucionarPokemon(int indiceMano, int destinoCampo) {
        if (juego.esPrimerTurnoActual()) {
            vista.mostrarError("No puedes evolucionar en tu primer turno");
            return;
        }
        if (indiceMano < 0) {
            vista.mostrarError("Selecciona primero una carta de evolucion de tu mano");
            return;
        }
        String resultado = juego.evolucionarPokemon(indiceMano, destinoCampo);
        vista.mostrarMensaje(resultado);
        vista.actualizarEstado(juego, fasePreparacion);
    }

    public void usarCartaEntrenador(int indiceMano) {
        if (indiceMano < 0) {
            vista.mostrarError("Selecciona primero una carta de Entrenador de tu mano");
            return;
        }
        String resultado = juego.jugarEntrenador(indiceMano);
        vista.mostrarMensaje(resultado);
        vista.actualizarEstado(juego, fasePreparacion);
    }

    public void retirarPokemon(int indiceBanca) {
        Jugador jugador = juego.getJugadorActivo();
        if (jugador.getBanca().isEmpty()) {
            vista.mostrarError("No tienes Pokemon en la banca para realizar el cambio");
            return;
        }
        int costo = jugador.getPokemonActivo().getCostoRetiradaActual();
        if (jugador.getPokemonActivo().getEnergias() < costo) {
            vista.mostrarError(jugador.getPokemonActivo().getNombre() + " necesita " + costo + " energias para retirarse");
            return;
        }
        String resultado = juego.retirarPokemon(indiceBanca);
        vista.mostrarMensaje(resultado);
        vista.actualizarEstado(juego, fasePreparacion);
    }

    public boolean atacar(int numeroAtaque) {
        Jugador jugador = juego.getJugadorActivo();
        if (juego.esPrimerTurnoActual() && jugador == juego.getJugador1()) {
            vista.mostrarError("El jugador que empieza no puede atacar en su primer turno");
            return false;
        }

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
    }

    public void reemplazarPokemonDebilitado(int indiceBancaRival) {
        String resultado = juego.elegirReemplazoRival(indiceBancaRival);
        vista.mostrarMensaje(resultado);
        vista.actualizarEstado(juego, fasePreparacion);
    }

    public void terminarTurno() {
        String resultado = juego.terminarTurno();
        vista.mostrarMensaje(resultado);
        vista.actualizarEstado(juego, fasePreparacion);
    }
}