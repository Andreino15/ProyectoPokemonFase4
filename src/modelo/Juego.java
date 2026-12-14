package modelo;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

public class Juego {

    private Jugador jugador1;
    private Jugador jugador2;
    private Jugador jugadorActivo;
    private Jugador jugadorRival;

    private boolean energiaUsada;
    private boolean soporteUsado;
    private boolean primerTurnoJ1;
    private boolean primerTurnoJ2;
    private boolean partidaTerminada;
    private boolean esperandoReemplazo;
    private String ganador;
    private String mensajeFinPartida;

    private Map<String, String> tablaDebilidades;
    private Queue<String> historialEventos;

    public Juego(String nombreJ1, int mazoJ1, String nombreJ2, int mazoJ2) {
        this.jugador1 = new Jugador(nombreJ1, mazoJ1);
        this.jugador2 = new Jugador(nombreJ2, mazoJ2);
        inicializarEstadoNuevo();
    }

    public Juego(String nombreJ1, Mazo mazoJ1, String nombreJ2, Mazo mazoJ2) {
        this.jugador1 = new Jugador(nombreJ1, mazoJ1);
        this.jugador2 = new Jugador(nombreJ2, mazoJ2);
        inicializarEstadoNuevo();
    }

    public Juego(Jugador j1, Jugador j2, int turnoActual, boolean energiaUsada,
                 boolean soporteUsado, boolean primerTurnoJ1, boolean primerTurnoJ2) {
        this.jugador1 = j1;
        this.jugador2 = j2;
        if (turnoActual == 2) {
            this.jugadorActivo = jugador2;
            this.jugadorRival = jugador1;
        } else {
            this.jugadorActivo = jugador1;
            this.jugadorRival = jugador2;
        }
        this.energiaUsada = energiaUsada;
        this.soporteUsado = soporteUsado;
        this.primerTurnoJ1 = primerTurnoJ1;
        this.primerTurnoJ2 = primerTurnoJ2;
        this.partidaTerminada = false;
        this.esperandoReemplazo = false;
        this.ganador = null;
        this.mensajeFinPartida = "";

        inicializarEstructuras();
        registrarEvento("Partida cargada desde archivo");
    }

    private void inicializarEstadoNuevo() {
        this.jugadorActivo = jugador1;
        this.jugadorRival = jugador2;

        this.energiaUsada = false;
        this.soporteUsado = false;
        this.primerTurnoJ1 = true;
        this.primerTurnoJ2 = true;
        this.partidaTerminada = false;
        this.esperandoReemplazo = false;
        this.ganador = null;
        this.mensajeFinPartida = "";

        inicializarEstructuras();

        repartirManoInicial(jugador1);
        repartirManoInicial(jugador2);
    }

    private void inicializarEstructuras() {
        this.tablaDebilidades = new HashMap<String, String>();
        this.tablaDebilidades.put("Agua", "Electrico");
        this.tablaDebilidades.put("Fuego", "Agua");

        this.historialEventos = new LinkedList<String>();
    }

    private void registrarEvento(String evento) {
        if (historialEventos.size() >= 10) {
            historialEventos.poll();
        }
        historialEventos.offer(evento);
    }

    private void repartirManoInicial(Jugador jugador) {
        int cantidadPokemon = 0;

        while (cantidadPokemon < 1) {
            cantidadPokemon = 0;
            for (int i = 0; i < 5; i++) {
                jugador.robarCarta();
            }
            for (int i = 0; i < jugador.getMano().size(); i++) {
                Carta carta = jugador.getMano().get(i);
                if (carta instanceof Pokemon && !(carta instanceof EvolucionPokemon)) {
                    cantidadPokemon++;
                    if (cantidadPokemon >= 1) {
                        break;
                    }
                }
            }
            if (cantidadPokemon < 1) {
                jugador.getMazo().getCartas().addAll(jugador.getMano());
                jugador.getMano().clear();
                Collections.shuffle(jugador.getMazo().getCartas());
            }
        }
    }

    public String elegirPokemonInicial(Jugador jugador, int eleccion) throws JugadaInvalidaException {
        if (jugador.getPokemonActivo() != null) {
            throw new JugadaInvalidaException("Ya tienes un Pokemon activo inicial");
        }
        if (eleccion < 0 || eleccion >= jugador.getMano().size()) {
            throw new JugadaInvalidaException("Numero de carta invalido");
        }

        Carta cartaElegida = jugador.getMano().get(eleccion);
        if (cartaElegida instanceof Pokemon && !(cartaElegida instanceof EvolucionPokemon)) {
            Pokemon pokeInicial = (Pokemon) cartaElegida;
            pokeInicial.setEntroEsteTurno(true);
            jugador.setPokemonActivo(pokeInicial);
            jugador.getMano().remove(eleccion);
            String msg = jugador.getNombre() + " ha lanzado a " + jugador.getPokemonActivo().getNombre() + " | " + jugador.getPokemonActivo().getTipo();
            registrarEvento(msg);
            return msg;
        } else {
            throw new JugadaInvalidaException("Debes escoger un Pokemon basico");
        }
    }

    public String iniciarPrimerTurno() throws JugadaInvalidaException {
        if (jugador1.getPokemonActivo() == null || jugador2.getPokemonActivo() == null) {
            throw new JugadaInvalidaException("Ambos jugadores deben escoger su Pokemon activo");
        }
        jugadorActivo = jugador1;
        jugadorRival = jugador2;
        energiaUsada = false;
        soporteUsado = false;
        jugadorActivo.robarCarta();
        String msg = "Turno de " + jugadorActivo.getNombre();
        registrarEvento(msg);
        return msg;
    }

    private int calcularDano(Pokemon atacante, Pokemon defensor, int danoBase) {
        String tipoAtacante = atacante.getTipo();
        String tipoDefensor = defensor.getTipo();

        String debilidadDefensor = tablaDebilidades.get(tipoDefensor);
        if (debilidadDefensor != null && debilidadDefensor.equals(tipoAtacante)) {
            return danoBase + 20;
        }
        return danoBase;
    }

    public String bajarPokemonABanca(int indiceBanca) throws JugadaInvalidaException {
        validarTurnoDisponible();
        if (jugadorActivo.getBanca().size() >= 2) {
            throw new JugadaInvalidaException("Tu banca ya esta llena");
        }
        if (indiceBanca < 0 || indiceBanca >= jugadorActivo.getMano().size()) {
            throw new JugadaInvalidaException("Numero de carta fuera de rango");
        }

        Carta carta = jugadorActivo.getMano().get(indiceBanca);
        if (carta instanceof Pokemon && !(carta instanceof EvolucionPokemon)) {
            Pokemon pokeBanca = (Pokemon) jugadorActivo.getMano().remove(indiceBanca);
            pokeBanca.setEntroEsteTurno(true);
            jugadorActivo.getBanca().add(pokeBanca);
            String msg = "Bajaste a " + pokeBanca.getNombre() + " a la banca";
            registrarEvento(msg);
            return msg;
        } else if (carta instanceof EvolucionPokemon) {
            throw new JugadaInvalidaException("Una carta de evolucion solo entra evolucionando");
        } else {
            throw new JugadaInvalidaException("Esa carta no es un Pokemon basico");
        }
    }

    public String adjuntarEnergia(int energiaSeleccion) throws JugadaInvalidaException {
        validarTurnoDisponible();
        if (energiaUsada) {
            throw new JugadaInvalidaException("Ya adjuntaste tu energia disponible en este turno");
        }
        Pokemon pokeActivo = jugadorActivo.getPokemonActivo();
        if (energiaSeleccion == 0) {
            pokeActivo.agregarEnergia(1);
            energiaUsada = true;
            String msg = "Energia añadida a " + pokeActivo.getNombre();
            registrarEvento(msg);
            return msg;
        } else if (energiaSeleccion >= 1 && energiaSeleccion <= jugadorActivo.getBanca().size()) {
            Pokemon destino = jugadorActivo.getBanca().get(energiaSeleccion - 1);
            destino.agregarEnergia(1);
            energiaUsada = true;
            String msg = "Energia añadida a " + destino.getNombre();
            registrarEvento(msg);
            return msg;
        } else {
            throw new JugadaInvalidaException("Destino de energia fuera de rango");
        }
    }

    public String evolucionarPokemon(int indiceMano, int destino) throws JugadaInvalidaException {
        validarTurnoDisponible();
        if (esPrimerTurnoActual()) {
            throw new JugadaInvalidaException("No puedes evolucionar en tu primer turno");
        }
        if (indiceMano < 0 || indiceMano >= jugadorActivo.getMano().size()) {
            throw new JugadaInvalidaException("Numero de carta fuera de rango");
        }
        Carta cartaElegida = jugadorActivo.getMano().get(indiceMano);
        if (!(cartaElegida instanceof EvolucionPokemon)) {
            throw new JugadaInvalidaException("Esa carta no es una evolucion");
        }
        EvolucionPokemon cartaEvo = (EvolucionPokemon) cartaElegida;

        Pokemon objetivo = null;
        if (destino == 0) {
            objetivo = jugadorActivo.getPokemonActivo();
        } else if (destino >= 1 && destino <= jugadorActivo.getBanca().size()) {
            objetivo = jugadorActivo.getBanca().get(destino - 1);
        } else {
            throw new JugadaInvalidaException("Pokemon destino fuera de rango");
        }

        if (objetivo.isEntroEsteTurno()) {
            throw new JugadaInvalidaException("No puedes evolucionar un Pokemon que entro en este turno");
        }
        if (objetivo.isEvolucionoEsteTurno()) {
            throw new JugadaInvalidaException("Este Pokemon ya evoluciono en este turno");
        }
        if (!objetivo.getNombre().equals(cartaEvo.getEvolucionaDe())) {
            throw new JugadaInvalidaException(cartaEvo.getNombre() + " solo evoluciona de " + cartaEvo.getEvolucionaDe());
        }

        String nombreAnterior = objetivo.getNombre();
        objetivo.evolucionar(cartaEvo);
        jugadorActivo.getMano().remove(indiceMano);
        String msg = nombreAnterior + " evoluciono a " + objetivo.getNombre();
        registrarEvento(msg);
        return msg;
    }

    public String jugarEntrenador(int indiceCarta) throws JugadaInvalidaException {
        validarTurnoDisponible();
        if (indiceCarta < 0 || indiceCarta >= jugadorActivo.getMano().size()) {
            throw new JugadaInvalidaException("Numero de carta fuera de rango");
        }
        Carta cartaElegida = jugadorActivo.getMano().get(indiceCarta);
        if (!(cartaElegida instanceof Entrenador)) {
            throw new JugadaInvalidaException("No es una carta de tipo Entrenador");
        }

        Entrenador cartaEntrenador = (Entrenador) cartaElegida;
        if (cartaEntrenador.getTipo().equals("Soporte") && soporteUsado) {
            throw new JugadaInvalidaException("Ya jugaste una carta de Soporte en este turno");
        }

        if (cartaEntrenador.getTipo().equals("Soporte")) {
            soporteUsado = true;
        }
        jugadorActivo.getMano().remove(indiceCarta);
        String msg = cartaEntrenador.activar(jugadorActivo);
        registrarEvento(msg);
        return msg;
    }

    public String retirarPokemon(int indiceCambio) throws JugadaInvalidaException {
        validarTurnoDisponible();
        if (jugadorActivo.getBanca().isEmpty()) {
            throw new JugadaInvalidaException("No tienes Pokemon en la banca para realizar el cambio");
        }
        Pokemon pokeActivo = jugadorActivo.getPokemonActivo();
        int costoRetirada = pokeActivo.getCostoRetiradaActual();
        if (pokeActivo.getEnergias() < costoRetirada) {
            throw new JugadaInvalidaException(pokeActivo.getNombre() + " necesita " + costoRetirada + " energias para retirarse");
        }
        if (indiceCambio < 0 || indiceCambio >= jugadorActivo.getBanca().size()) {
            throw new JugadaInvalidaException("Pokemon de banca fuera de rango");
        }

        pokeActivo.quitarEnergia(costoRetirada);
        Pokemon nuevoActivo = jugadorActivo.getBanca().get(indiceCambio);
        jugadorActivo.getBanca().remove(indiceCambio);
        jugadorActivo.getBanca().add(pokeActivo);
        jugadorActivo.setPokemonActivo(nuevoActivo);
        String msg = "Retiraste a " + pokeActivo.getNombre() + " Ahora peleas con " + nuevoActivo.getNombre();
        registrarEvento(msg);
        return msg;
    }

    public String atacar(int ataqueElegido) throws JugadaInvalidaException {
        validarTurnoDisponible();
        if (jugadorActivo == jugador1 && primerTurnoJ1) {
            throw new JugadaInvalidaException("El jugador que empieza no puede atacar en su primer turno");
        }

        Pokemon pokeActivo = jugadorActivo.getPokemonActivo();
        int costoNecesario = 0;
        int danoBase = 0;
        String nombreAtaque = "";
        boolean ataqueValido = false;

        if (ataqueElegido == 1) {
            costoNecesario = pokeActivo.getCostoEnergia1();
            danoBase = pokeActivo.getDanoAtaque1();
            nombreAtaque = pokeActivo.getNombreAtaque1();
            ataqueValido = true;
        } else if (ataqueElegido == 2 && pokeActivo.getNombreAtaque2() != null) {
            costoNecesario = pokeActivo.getCostoEnergia2();
            danoBase = pokeActivo.getDanoAtaque2();
            nombreAtaque = pokeActivo.getNombreAtaque2();
            ataqueValido = true;
        }

        if (!ataqueValido) {
            throw new JugadaInvalidaException("Ataque invalido");
        }
        if (pokeActivo.getEnergias() < costoNecesario) {
            throw new JugadaInvalidaException("No tienes suficientes energias para usar " + nombreAtaque);
        }

        String mensaje = pokeActivo.getNombre() + " uso " + nombreAtaque;
        int danoTotal = calcularDano(pokeActivo, jugadorRival.getPokemonActivo(), danoBase);
        if (danoTotal > danoBase) {
            mensaje = mensaje + " | Debilidad provocada";
        }

        int psActuales2 = jugadorRival.getPokemonActivo().getPs();
        jugadorRival.getPokemonActivo().setPs(psActuales2 - danoTotal);
        mensaje = mensaje + " | El rival recibe " + danoTotal + " de dano y le quedan " + jugadorRival.getPokemonActivo().getPs() + " ps";

        if (jugadorRival.getPokemonActivo().getPs() <= 0) {
            mensaje = mensaje + " | " + jugadorRival.getPokemonActivo().getNombre() + " se ha debilitado";

            int premios = 1;
            if (jugadorRival.getPokemonActivo().getNombre().endsWith("ex")) {
                premios = 2;
                mensaje = mensaje + " | Derrotaste a un Pokemon-ex Obtienes 2 puntos";
            } else {
                mensaje = mensaje + " | Obtienes 1 punto";
            }

            for (int i = 0; i < premios; i++) {
                jugadorActivo.incrementarRondasGanadas();
            }

            mensaje = mensaje + " | Puntos de premio de " + jugadorActivo.getNombre() + " " + jugadorActivo.getRondasGanadas() + "/3";

            if (jugadorActivo.getRondasGanadas() >= 3) {
                partidaTerminada = true;
                ganador = jugadorActivo.getNombre();
                mensajeFinPartida = jugadorActivo.getNombre() + " HA GANADO LA PARTIDA";
                registrarEvento(mensaje);
                return mensaje + " | " + mensajeFinPartida;
            }

            if (jugadorRival.getBanca().isEmpty()) {
                partidaTerminada = true;
                ganador = jugadorActivo.getNombre();
                mensajeFinPartida = jugadorRival.getNombre() + " no tiene Pokemon en la banca " + jugadorActivo.getNombre() + " HA GANADO LA PARTIDA";
                registrarEvento(mensaje);
                return mensaje + " | " + mensajeFinPartida;
            }

            jugadorRival.setPokemonActivo(null);
            esperandoReemplazo = true;
            registrarEvento(mensaje);
            return mensaje + " | " + jugadorRival.getNombre() + " elige un Pokemon de tu banca para seguir jugando";
        }

        registrarEvento(mensaje);
        String turnoSiguiente = terminarTurno();
        return mensaje + " | " + turnoSiguiente;
    }

    public String elegirReemplazoRival(int reemplazo) throws JugadaInvalidaException {
        if (!esperandoReemplazo) {
            throw new JugadaInvalidaException("No hay reemplazo pendiente");
        }
        if (reemplazo < 0 || reemplazo >= jugadorRival.getBanca().size()) {
            throw new JugadaInvalidaException("Numero de Pokemon en banca invalido");
        }

        jugadorRival.setPokemonActivo(jugadorRival.getBanca().get(reemplazo));
        jugadorRival.getBanca().remove(reemplazo);
        esperandoReemplazo = false;
        String mensaje = jugadorRival.getNombre() + " juega con " + jugadorRival.getPokemonActivo().getNombre();
        registrarEvento(mensaje);
        String turnoSiguiente = terminarTurno();
        return mensaje + " | " + turnoSiguiente;
    }

    public String terminarTurno() throws JugadaInvalidaException {
        validarTurnoDisponible();

        String nombreAnterior = jugadorActivo.getNombre();

        if (jugadorActivo == jugador1) {
            primerTurnoJ1 = false;
            jugadorActivo = jugador2;
            jugadorRival = jugador1;
        } else {
            primerTurnoJ2 = false;
            jugadorActivo = jugador1;
            jugadorRival = jugador2;
        }

        energiaUsada = false;
        soporteUsado = false;

        jugadorActivo.getPokemonActivo().reiniciarReduccionRetirada();
        jugadorActivo.getPokemonActivo().setEntroEsteTurno(false);
        jugadorActivo.getPokemonActivo().setEvolucionoEsteTurno(false);

        for (int i = 0; i < jugadorActivo.getBanca().size(); i++) {
            jugadorActivo.getBanca().get(i).setEntroEsteTurno(false);
            jugadorActivo.getBanca().get(i).setEvolucionoEsteTurno(false);
        }

        jugadorActivo.robarCarta();
        String msg = nombreAnterior + " termina su turno | Turno de " + jugadorActivo.getNombre();
        registrarEvento(msg);
        return msg;
    }

    private void validarTurnoDisponible() throws JugadaInvalidaException {
        if (partidaTerminada) {
            throw new JugadaInvalidaException("La partida ya termino");
        }
        if (esperandoReemplazo) {
            throw new JugadaInvalidaException("El rival debe elegir un Pokemon de su banca para continuar");
        }
    }

    public Jugador getJugador1() { return jugador1; }
    public Jugador getJugador2() { return jugador2; }
    public Jugador getJugadorActivo() { return jugadorActivo; }
    public Jugador getJugadorRival() { return jugadorRival; }
    public boolean energiaUsada() { return energiaUsada; }
    public boolean isEnergiaUsada() { return energiaUsada; }
    public boolean soporteUsado() { return soporteUsado; }
    public boolean isSoporteUsado() { return soporteUsado; }
    public boolean isPrimerTurnoJ1() { return primerTurnoJ1; }
    public boolean isPrimerTurnoJ2() { return primerTurnoJ2; }
    public Queue<String> getHistorialEventos() { return historialEventos; }

    public boolean esPrimerTurnoActual() {
        if (jugadorActivo == jugador1) {
            return primerTurnoJ1;
        }
        return primerTurnoJ2;
    }

    public boolean partidaTerminada() { return partidaTerminada; }
    public boolean esperandoReemplazo() { return esperandoReemplazo; }
    public String getGanador() { return ganador; }
    public String getMensajeFinPartida() { return mensajeFinPartida; }
}