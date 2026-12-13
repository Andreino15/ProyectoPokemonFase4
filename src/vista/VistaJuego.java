package vista;

import controlador.ControladorJuego;
import modelo.Juego;

public interface VistaJuego {
    void setControlador(ControladorJuego controlador);
    void iniciar();
    void actualizarEstado(Juego juego, int fasePreparacion);
    void mostrarMensaje(String mensaje);
    void mostrarError(String mensaje);
    void pedirReemplazoRival(Juego juego);
    void anunciarGanador(String ganador, String detalle);
} 
