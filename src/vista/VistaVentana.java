package vista;

import controlador.ControladorJuego;
import modelo.Juego;

public class VistaVentana implements VistaJuego {

    private ControladorJuego controlador;
    private VentanaInicio ventanaInicio;
    private VentanaJuego ventanaJuego;

    public void setControlador(ControladorJuego controlador) {
        this.controlador = controlador;
    }

    public void iniciar() {
        ventanaInicio = new VentanaInicio(controlador);
        ventanaInicio.setVisible(true);
    }

    public void actualizarEstado(Juego juego, int fasePreparacion) {
        if (ventanaJuego == null) {
            ventanaJuego = new VentanaJuego(controlador);
            ventanaJuego.setVisible(true);
            if (ventanaInicio != null) {
                ventanaInicio.dispose();
            }
        }
        ventanaJuego.actualizarDesdeControlador(juego, fasePreparacion);
    }

    public void mostrarMensaje(String mensaje) {
        if (ventanaJuego == null) {
            ventanaJuego = new VentanaJuego(controlador);
            ventanaJuego.setVisible(true);
            if (ventanaInicio != null) {
                ventanaInicio.dispose();
            }
        }
        ventanaJuego.agregarRegistro(mensaje);
    }

    public void mostrarError(String mensaje) {
        if (ventanaJuego != null && ventanaJuego.isVisible()) {
            ventanaJuego.mostrarAviso(mensaje);
        } else if (ventanaInicio != null) {
            ventanaInicio.mostrarAviso(mensaje);
        }
    }

    public void pedirReemplazoRival(Juego juego) {
        if (ventanaJuego != null) {
            ventanaJuego.mostrarTransicionTurno(juego.getJugadorRival().getNombre());
        }
    }

    public void anunciarGanador(String ganador, String detalle) {
        if (ventanaJuego != null) {
            ventanaJuego.mostrarFinDePartida(ganador, detalle);
        }
    }
}