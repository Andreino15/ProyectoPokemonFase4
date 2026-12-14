package modelo;

import java.util.ArrayList;
import java.util.List;

public class Jugador {
    private String nombre;
    private Mazo mazo;
    private List<Carta> mano;
    private Pokemon pokemonActivo;
    private List<Pokemon> banca;
    private int rondasGanadas;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.mazo = new Mazo();
        this.mano = new ArrayList<Carta>();
        this.banca = new ArrayList<Pokemon>();
    }

    public Jugador(String nombre, int opcionMazo) {
        this.nombre = nombre;
        this.mazo = new Mazo(opcionMazo);
        this.mano = new ArrayList<Carta>();
        this.banca = new ArrayList<Pokemon>();
    }

    public Jugador(String nombre, Mazo mazoPersonalizado) {
        this.nombre = nombre;
        this.mazo = mazoPersonalizado;
        this.mano = new ArrayList<Carta>();
        this.banca = new ArrayList<Pokemon>();
    }

    public Jugador(String nombre, Mazo mazo, List<Carta> mano, Pokemon pokemonActivo, List<Pokemon> banca, int rondasGanadas) {
        this.nombre = nombre;
        this.mazo = mazo;
        this.mano = mano;
        this.pokemonActivo = pokemonActivo;
        this.banca = banca;
        this.rondasGanadas = rondasGanadas;
    }

    public boolean robarCarta() {
        Carta robada = mazo.robarDeArriba();
        if (robada != null) {
            mano.add(robada);
            return true;
        } else {
            return false;
        }
    }

    public void setPokemonActivo(Pokemon pokemon) {
        this.pokemonActivo = pokemon;
    }

    public String getNombre() { return nombre; }
    public Mazo getMazo() { return mazo; }
    public List<Carta> getMano() { return mano; }
    public Pokemon getPokemonActivo() { return pokemonActivo; }
    public List<Pokemon> getBanca() { return banca; }
    public int getRondasGanadas() { return rondasGanadas; }
    public void incrementarRondasGanadas() {
        this.rondasGanadas++;
    }
}