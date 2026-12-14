package modelo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class GestorArchivos {

    public static void guardarMazo(Mazo mazo, String rutaArchivo) throws ArchivoJuegoException {
        if (mazo == null) {
            throw new ArchivoJuegoException("No hay un mazo para guardar");
        }
        try {
            File archivo = new File(rutaArchivo);
            if (archivo.getParentFile() != null) {
                archivo.getParentFile().mkdirs();
            }
            PrintWriter escritor = new PrintWriter(new FileWriter(archivo));
            List<Carta> lista = mazo.obtenerListaCartas();
            for (int i = 0; i < lista.size(); i++) {
                escritor.println(convertirCartaATexto(lista.get(i)));
            }
            escritor.close();
        } catch (IOException e) {
            throw new ArchivoJuegoException("No se pudo guardar el mazo en el archivo: " + rutaArchivo);
        }
    }

    public static Mazo cargarMazo(String rutaArchivo) throws ArchivoJuegoException, MazoInvalidoException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists() || !archivo.isFile()) {
            throw new ArchivoJuegoException("El archivo de mazo no existe: " + rutaArchivo);
        }

        List<Carta> cartasLeidas = new ArrayList<Carta>();
        BufferedReader lector = null;

        try {
            lector = new BufferedReader(new FileReader(archivo));
            String linea;
            int numeroLinea = 0;

            while ((linea = lector.readLine()) != null) {
                numeroLinea = numeroLinea + 1;
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                Carta carta = construirCartaDesdeTexto(linea, numeroLinea);
                cartasLeidas.add(carta);
            }
        } catch (IOException e) {
            throw new ArchivoJuegoException("Error al leer el archivo de mazo: " + rutaArchivo);
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                } catch (IOException e) {
                    // Cierre seguro del lector
                }
            }
        }

        if (cartasLeidas.isEmpty()) {
            throw new ArchivoJuegoException("El archivo de mazo esta vacio");
        }

        return new Mazo(cartasLeidas, true);
    }

    public static void guardarPartida(Juego juego, String rutaArchivo) throws ArchivoJuegoException {
        if (juego == null) {
            throw new ArchivoJuegoException("No hay una partida activa para guardar");
        }
        try {
            File archivo = new File(rutaArchivo);
            if (archivo.getParentFile() != null) {
                archivo.getParentFile().mkdirs();
            }
            PrintWriter escritor = new PrintWriter(new FileWriter(archivo));

            int turnoActual = 1;
            if (juego.getJugadorActivo() == juego.getJugador2()) {
                turnoActual = 2;
            }

            escritor.println("ESTADO;" + turnoActual + ";"
                    + juego.isEnergiaUsada() + ";"
                    + juego.isSoporteUsado() + ";"
                    + juego.isPrimerTurnoJ1() + ";"
                    + juego.isPrimerTurnoJ2());

            escribirJugador(escritor, "J1", juego.getJugador1());
            escribirJugador(escritor, "J2", juego.getJugador2());

            escritor.close();
        } catch (IOException e) {
            throw new ArchivoJuegoException("No se pudo guardar la partida en: " + rutaArchivo);
        }
    }

    public static Juego cargarPartida(String rutaArchivo) throws ArchivoJuegoException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists() || !archivo.isFile()) {
            throw new ArchivoJuegoException("El archivo de partida no existe: " + rutaArchivo);
        }

        BufferedReader lector = null;
        try {
            lector = new BufferedReader(new FileReader(archivo));
            String lineaEstado = lector.readLine();
            if (lineaEstado == null || !lineaEstado.startsWith("ESTADO;")) {
                throw new ArchivoJuegoException("El archivo de partida esta danado o no tiene encabezado valido");
            }

            String[] datosEstado = lineaEstado.split(";");
            if (datosEstado.length < 6) {
                throw new ArchivoJuegoException("Encabezado de estado incompleto en el archivo");
            }

            int turnoActual = Integer.parseInt(datosEstado[1]);
            boolean energiaUsada = Boolean.parseBoolean(datosEstado[2]);
            boolean soporteUsado = Boolean.parseBoolean(datosEstado[3]);
            boolean primerTurnoJ1 = Boolean.parseBoolean(datosEstado[4]);
            boolean primerTurnoJ2 = Boolean.parseBoolean(datosEstado[5]);

            Jugador j1 = leerJugador(lector, "J1");
            Jugador j2 = leerJugador(lector, "J2");

            return new Juego(j1, j2, turnoActual, energiaUsada, soporteUsado, primerTurnoJ1, primerTurnoJ2);

        } catch (NumberFormatException e) {
            throw new ArchivoJuegoException("Datos numericos corruptos en el archivo de partida");
        } catch (IOException e) {
            throw new ArchivoJuegoException("Error de lectura en el archivo de partida");
        } finally {
            if (lector != null) {
                try {
                    lector.close();
                } catch (IOException e) {
                    // Cierre seguro del lector
                }
            }
        }
    }

    private static void escribirJugador(PrintWriter escritor, String etiqueta, Jugador j) {
        escritor.println(etiqueta + ";" + j.getNombre() + ";" + j.getRondasGanadas());

        if (j.getPokemonActivo() != null) {
            escritor.println(etiqueta + "_ACTIVO;" + convertirPokemonEnJuegoATexto(j.getPokemonActivo()));
        } else {
            escritor.println(etiqueta + "_ACTIVO;NINGUNO");
        }

        escritor.println(etiqueta + "_BANCA;" + j.getBanca().size());
        for (int i = 0; i < j.getBanca().size(); i++) {
            escritor.println(convertirPokemonEnJuegoATexto(j.getBanca().get(i)));
        }

        escritor.println(etiqueta + "_MANO;" + j.getMano().size());
        for (int i = 0; i < j.getMano().size(); i++) {
            escritor.println(convertirCartaATexto(j.getMano().get(i)));
        }

        List<Carta> cartasMazo = j.getMazo().obtenerListaCartas();
        escritor.println(etiqueta + "_MAZO;" + cartasMazo.size());
        for (int i = 0; i < cartasMazo.size(); i++) {
            escritor.println(convertirCartaATexto(cartasMazo.get(i)));
        }
    }

    private static Jugador leerJugador(BufferedReader lector, String etiqueta) throws IOException, ArchivoJuegoException {
        String lineaJugador = lector.readLine();
        if (lineaJugador == null || !lineaJugador.startsWith(etiqueta + ";")) {
            throw new ArchivoJuegoException("Faltan datos del jugador " + etiqueta);
        }
        String[] partesJugador = lineaJugador.split(";");
        if (partesJugador.length < 3) {
            throw new ArchivoJuegoException("Linea de jugador incompleta para " + etiqueta);
        }
        String nombre = partesJugador[1];
        int puntos = Integer.parseInt(partesJugador[2]);

        String lineaActivo = lector.readLine();
        if (lineaActivo == null || !lineaActivo.startsWith(etiqueta + "_ACTIVO;")) {
            throw new ArchivoJuegoException("Falta el Pokemon activo de " + etiqueta);
        }
        String restoActivo = lineaActivo.substring((etiqueta + "_ACTIVO;").length());
        Pokemon activo = null;
        if (!restoActivo.equals("NINGUNO")) {
            activo = construirPokemonEnJuegoDesdeTexto(restoActivo);
        }

        String lineaBanca = lector.readLine();
        if (lineaBanca == null || !lineaBanca.startsWith(etiqueta + "_BANCA;")) {
            throw new ArchivoJuegoException("Falta la seccion de banca de " + etiqueta);
        }
        int cantBanca = Integer.parseInt(lineaBanca.split(";")[1]);
        List<Pokemon> banca = new ArrayList<Pokemon>();
        for (int i = 0; i < cantBanca; i++) {
            String lineaPoke = lector.readLine();
            if (lineaPoke == null) {
                throw new ArchivoJuegoException("Faltan Pokemon en la banca de " + etiqueta);
            }
            banca.add(construirPokemonEnJuegoDesdeTexto(lineaPoke));
        }

        String lineaMano = lector.readLine();
        if (lineaMano == null || !lineaMano.startsWith(etiqueta + "_MANO;")) {
            throw new ArchivoJuegoException("Falta la seccion de mano de " + etiqueta);
        }
        int cantMano = Integer.parseInt(lineaMano.split(";")[1]);
        List<Carta> mano = new ArrayList<Carta>();
        for (int i = 0; i < cantMano; i++) {
            String lineaCarta = lector.readLine();
            if (lineaCarta == null) {
                throw new ArchivoJuegoException("Faltan cartas en la mano de " + etiqueta);
            }
            mano.add(construirCartaDesdeTexto(lineaCarta, i + 1));
        }

        String lineaMazo = lector.readLine();
        if (lineaMazo == null || !lineaMazo.startsWith(etiqueta + "_MAZO;")) {
            throw new ArchivoJuegoException("Falta la seccion de mazo de " + etiqueta);
        }
        int cantMazo = Integer.parseInt(lineaMazo.split(";")[1]);
        List<Carta> cartasMazo = new ArrayList<Carta>();
        for (int i = 0; i < cantMazo; i++) {
            String lineaCarta = lector.readLine();
            if (lineaCarta == null) {
                throw new ArchivoJuegoException("Faltan cartas en el mazo de " + etiqueta);
            }
            cartasMazo.add(construirCartaDesdeTexto(lineaCarta, i + 1));
        }

        Mazo mazoRestaurado = new Mazo(cartasMazo);
        return new Jugador(nombre, mazoRestaurado, mano, activo, banca, puntos);
    }

    private static String convertirCartaATexto(Carta c) {
        if (c instanceof EvolucionPokemon) {
            EvolucionPokemon evo = (EvolucionPokemon) c;
            return "EVOLUCION;" + evo.getNombre() + ";" + evo.getTipo() + ";"
                    + evo.getPsMaximos() + ";" + evo.getCostoRetirada() + ";"
                    + evo.getNombreAtaque1() + ";" + evo.getCostoEnergia1() + ";" + evo.getDanoAtaque1() + ";"
                    + evo.getEtapa() + ";" + evo.getEvolucionaDe();
        }
        if (c instanceof Pokemon) {
            Pokemon p = (Pokemon) c;
            String at2 = p.getNombreAtaque2();
            if (at2 == null) {
                at2 = "NINGUNO";
            }
            return "POKEMON;" + p.getNombre() + ";" + p.getTipo() + ";"
                    + p.getPsMaximos() + ";" + p.getCostoRetirada() + ";"
                    + p.getNombreAtaque1() + ";" + p.getCostoEnergia1() + ";" + p.getDanoAtaque1() + ";"
                    + at2 + ";" + p.getCostoEnergia2() + ";" + p.getDanoAtaque2();
        }
        Entrenador ent = (Entrenador) c;
        return "ENTRENADOR;" + ent.getNombre() + ";" + ent.getTipo() + ";" + ent.getEfecto();
    }

    private static Carta construirCartaDesdeTexto(String linea, int numeroLinea) throws ArchivoJuegoException {
        try {
            String[] p = linea.split(";");
            String categoria = p[0];

            if (categoria.equals("POKEMON")) {
                if (p.length < 11) {
                    throw new ArchivoJuegoException("Linea " + numeroLinea + " incompleta para POKEMON");
                }
                String nombre = p[1];
                String tipo = p[2];
                int ps = Integer.parseInt(p[3]);
                int retirada = Integer.parseInt(p[4]);
                String at1 = p[5];
                int c1 = Integer.parseInt(p[6]);
                int d1 = Integer.parseInt(p[7]);
                String at2 = p[8];
                int c2 = Integer.parseInt(p[9]);
                int d2 = Integer.parseInt(p[10]);

                if (at2.equals("NINGUNO")) {
                    return new Pokemon(nombre, tipo, ps, retirada, at1, c1, d1);
                }
                return new Pokemon(nombre, tipo, ps, retirada, at1, c1, d1, at2, c2, d2);
            }

            if (categoria.equals("EVOLUCION")) {
                if (p.length < 10) {
                    throw new ArchivoJuegoException("Linea " + numeroLinea + " incompleta para EVOLUCION");
                }
                return new EvolucionPokemon(
                        p[1], p[2],
                        Integer.parseInt(p[3]), Integer.parseInt(p[4]),
                        p[5], Integer.parseInt(p[6]), Integer.parseInt(p[7]),
                        p[8], p[9]
                );
            }

            if (categoria.equals("ENTRENADOR")) {
                if (p.length < 4) {
                    throw new ArchivoJuegoException("Linea " + numeroLinea + " incompleta para ENTRENADOR");
                }
                return new Entrenador(p[1], p[2], p[3]);
            }

            throw new ArchivoJuegoException("Tipo de carta desconocido en linea " + numeroLinea + ": " + categoria);
        } catch (NumberFormatException e) {
            throw new ArchivoJuegoException("Numero invalido en la linea " + numeroLinea + " del archivo");
        }
    }

    private static String convertirPokemonEnJuegoATexto(Pokemon p) {
        String at2 = p.getNombreAtaque2();
        if (at2 == null) {
            at2 = "NINGUNO";
        }
        return p.getNombre() + ";" + p.getTipo() + ";"
                + p.getPs() + ";" + p.getPsMaximos() + ";"
                + p.getCostoRetirada() + ";" + p.getReduccionRetirada() + ";"
                + p.getEnergias() + ";" + p.getEtapa() + ";"
                + p.isEntroEsteTurno() + ";" + p.isEvolucionoEsteTurno() + ";"
                + p.getNombreAtaque1() + ";" + p.getCostoEnergia1() + ";" + p.getDanoAtaque1() + ";"
                + at2 + ";" + p.getCostoEnergia2() + ";" + p.getDanoAtaque2();
    }

    private static Pokemon construirPokemonEnJuegoDesdeTexto(String linea) throws ArchivoJuegoException {
        try {
            String[] p = linea.split(";");
            if (p.length < 16) {
                throw new ArchivoJuegoException("Datos de Pokemon en campo incompletos");
            }
            String nombre = p[0];
            String tipo = p[1];
            int ps = Integer.parseInt(p[2]);
            int psMaximos = Integer.parseInt(p[3]);
            int costoRetirada = Integer.parseInt(p[4]);
            int reduccionRetirada = Integer.parseInt(p[5]);
            int energias = Integer.parseInt(p[6]);
            String etapa = p[7];
            boolean entroEsteTurno = Boolean.parseBoolean(p[8]);
            boolean evolucionoEsteTurno = Boolean.parseBoolean(p[9]);
            String at1 = p[10];
            int c1 = Integer.parseInt(p[11]);
            int d1 = Integer.parseInt(p[12]);
            String at2 = p[13];
            int c2 = Integer.parseInt(p[14]);
            int d2 = Integer.parseInt(p[15]);

            Pokemon poke;
            if (at2.equals("NINGUNO")) {
                poke = new Pokemon(nombre, tipo, psMaximos, costoRetirada, at1, c1, d1);
            } else {
                poke = new Pokemon(nombre, tipo, psMaximos, costoRetirada, at1, c1, d1, at2, c2, d2);
            }
            poke.restaurarEstadoEnCampo(ps, reduccionRetirada, energias, etapa, entroEsteTurno, evolucionoEsteTurno);
            return poke;
        } catch (NumberFormatException e) {
            throw new ArchivoJuegoException("Numero invalido en los datos de un Pokemon en campo");
        }
    }
}