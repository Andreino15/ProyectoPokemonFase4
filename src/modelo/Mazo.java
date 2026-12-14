package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class Mazo {
    private Stack<Carta> cartas;

    public Mazo() {
        this.cartas = new Stack<Carta>();
        iniciarMazoFuegoElectrico();
        barajar();
    }

    public Mazo(int opcionMazo) {
        this.cartas = new Stack<Carta>();
        if (opcionMazo == 2) {
            iniciarMazoAguaIncoloro();
        } else {
            iniciarMazoFuegoElectrico();
        }
        barajar();
    }

 
    public Mazo(List<Carta> listaCartas) {
        this.cartas = new Stack<Carta>();
        for (int i = listaCartas.size() - 1; i >= 0; i--) {
            this.cartas.push(listaCartas.get(i));
        }
    }

  
    public Mazo(List<Carta> listaCartas, boolean barajarAlCrear) throws MazoInvalidoException {
        this.cartas = new Stack<Carta>();
        for (int i = 0; i < listaCartas.size(); i++) {
            this.cartas.push(listaCartas.get(i));
        }
        validarMazo();
        if (barajarAlCrear) {
            barajar();
        }
    }

    public void validarMazo() throws MazoInvalidoException {
        if (cartas.size() != 20) {
            throw new MazoInvalidoException("El mazo debe tener exactamente 20 cartas y tiene " + cartas.size());
        }

        Map<String, Integer> conteoPorNombre = new HashMap<String, Integer>();
        int cantidadBasicos = 0;

        for (int i = 0; i < cartas.size(); i++) {
            Carta c = cartas.get(i);
            String nombre = c.getNombre();

            int copias = 0;
            if (conteoPorNombre.containsKey(nombre)) {
                copias = conteoPorNombre.get(nombre);
            }
            copias = copias + 1;

            if (copias > 2) {
                throw new MazoInvalidoException("La carta " + nombre + " supera el maximo de 2 copias permitidas");
            }
            conteoPorNombre.put(nombre, copias);

            if (c instanceof Pokemon && !(c instanceof EvolucionPokemon)) {
                cantidadBasicos = cantidadBasicos + 1;
            }
        }

        if (cantidadBasicos < 1) {
            throw new MazoInvalidoException("El mazo debe incluir al menos 1 Pokemon basico");
        }
    }

    private void iniciarMazoFuegoElectrico() {
        cartas.push(new Pokemon("Pikachu", "Electrico", 60, 1, "Mordisco", 1, 20));
        cartas.push(new Pokemon("Pikachu", "Electrico", 60, 1, "Mordisco", 1, 20));
        cartas.push(new EvolucionPokemon("Raichu", "Electrico", 100, 1, "Trueno", 2, 60, "Fase 1", "Pikachu"));

        cartas.push(new Pokemon("Charmander", "Fuego", 60, 1, "Ascuas", 1, 30));
        cartas.push(new Pokemon("Charmander", "Fuego", 60, 1, "Ascuas", 1, 30));
        cartas.push(new EvolucionPokemon("Charmeleon", "Fuego", 90, 2, "Garra Ignea", 2, 50, "Fase 1", "Charmander"));
        cartas.push(new EvolucionPokemon("Charizard", "Fuego", 150, 2, "Giro Fuego", 4, 120, "Fase 2", "Charmeleon"));

        cartas.push(new Pokemon("Zapdos ex", "Electrico", 130, 1,
                "Picotazo", 1, 30,
                "Tormenta Electrica", 3, 100));

        cartas.push(new Pokemon("Moltres ex", "Fuego", 130, 1,
                "Aleteo", 1, 30,
                "Danza Infernal", 3, 70));

        cartas.push(new Pokemon("Mewtwo ex", "Psiquico", 150, 2,
                "Ataque Psiquico", 2, 50,
                "Psicorrayo", 3, 150));

        for (int i = 0; i < 2; i++) {
            cartas.push(new Entrenador("Investigacion del Profesor", "Soporte", "Roba 2 cartas del mazo"));
            cartas.push(new Entrenador("Pocion", "Objeto", "Cura 20 PS al Pokemon activo propio"));
            cartas.push(new Entrenador("Pokeball", "Objeto", "Busca en tu mazo 1 Pokemon basico y ponlo en tu mano"));
            cartas.push(new Entrenador("Turbo Velocidad", "Objeto", "Reduce en 1 el costo de retirada del Pokemon activo este turno"));
            cartas.push(new Entrenador("Misty", "Soporte", "Adjunta hasta 3 energia Agua a uno de tus Pokemon de Agua"));
        }
    }

    private void iniciarMazoAguaIncoloro() {
        cartas.push(new Pokemon("Squirtle", "Agua", 60, 1, "Placaje", 1, 20));
        cartas.push(new Pokemon("Squirtle", "Agua", 60, 1, "Placaje", 1, 20));
        cartas.push(new EvolucionPokemon("Wartortle", "Agua", 80, 1, "Salpicadura", 2, 40, "Fase 1", "Squirtle"));
        cartas.push(new EvolucionPokemon("Blastoise", "Agua", 150, 3, "Hidrobomba", 3, 100, "Fase 2", "Wartortle"));

        cartas.push(new Pokemon("Magikarp", "Agua", 30, 1, "Chapoteo", 1, 10));
        cartas.push(new EvolucionPokemon("Gyarados", "Agua", 150, 4, "Hiperrayo", 4, 100, "Fase 1", "Magikarp"));

        cartas.push(new Pokemon("Jigglypuff", "Incoloro", 70, 1, "Golpe", 1, 20));
        cartas.push(new EvolucionPokemon("Wigglytuff", "Incoloro", 110, 2, "Bofeton", 2, 50, "Fase 1", "Jigglypuff"));

        cartas.push(new Pokemon("Snorlax", "Incoloro", 150, 3, "Golpe Cuerpo", 3, 100));

        cartas.push(new Pokemon("Articuno ex", "Agua", 130, 1,
                "Viento Helado", 1, 30,
                "Ventisca", 3, 100));

        for (int i = 0; i < 2; i++) {
            cartas.push(new Entrenador("Investigacion del Profesor", "Soporte", "Roba 2 cartas del mazo"));
            cartas.push(new Entrenador("Pocion", "Objeto", "Cura 20 PS al Pokemon activo propio"));
            cartas.push(new Entrenador("Pokeball", "Objeto", "Busca en tu mazo 1 Pokemon basico y ponlo en tu mano"));
            cartas.push(new Entrenador("Turbo Velocidad", "Objeto", "Reduce en 1 el costo de retirada del Pokemon activo este turno"));
            cartas.push(new Entrenador("Misty", "Soporte", "Adjunta hasta 3 energia Agua a uno de tus Pokemon de Agua"));
        }
    }

    public void barajar() {
        Collections.shuffle(cartas);
    }

    public Carta robarDeArriba() {
        if (cartas.isEmpty()) {
            return null;
        }
        return cartas.pop();
    }

    public Stack<Carta> getCartas() {
        return cartas;
    }

    public List<Carta> obtenerListaCartas() {
        List<Carta> lista = new ArrayList<Carta>();
        for (int i = cartas.size() - 1; i >= 0; i--) {
            lista.add(cartas.get(i));
        }
        return lista;
    }
}