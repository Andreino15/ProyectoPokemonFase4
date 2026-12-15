# ProyectoPokemonFase4 — Pokémon TCG Pocket (Mini Proyecto 4)

Simulación por turnos de **Pokémon TCG Pocket** (expansión Genetic Apex) en **Java 21**, con arquitectura **MVC**, dos vistas intercambiables (consola y GUI Swing), persistencia en archivos de texto, manejo de excepciones propias y estructuras de datos justificadas.

## Integrantes

- **José David Palacios Vergara - bydavidp**
- **Andrés Moreno - Andreino15**

## Requisitos

- JDK 21 o superior (solo Java SE estándar, sin librerías externas).

## Instrucciones de ejecución

Compilar desde la raíz del proyecto (donde está `src/`):

```bash
javac -d bin src/Main.java src/modelo/*.java src/controlador/*.java src/vista/*.java
java -cp bin Main
```

O abrir el proyecto en un IDE (VS Code / NetBeans / IntelliJ) y ejecutar `src/Main.java`.

Al iniciar, el programa pregunta si jugar en **consola (1)** o **interfaz gráfica (2)**. Ambas vistas ejecutan exactamente las mismas reglas y funciones.

## Estructura del proyecto

```
├── datos/
│   ├── mazo1.txt                # Ejemplo de archivo de mazo (20 cartas)
│   └── partida_guardada1.txt    # Ejemplo de partida guardada
└── src/
    ├── Main.java                # Punto de entrada
    ├── modelo/                  # Reglas del juego y persistencia
    │   ├── Carta.java, Pokemon.java, EvolucionPokemon.java, Entrenador.java
    │   ├── Activable.java (interfaz)
    │   ├── Mazo.java, Jugador.java, Juego.java
    │   ├── GestorArchivos.java  # Guardado y carga de archivos
    │   ├── ArchivoJuegoException.java
    │   ├── JugadaInvalidaException.java
    │   └── MazoInvalidoException.java
    ├── controlador/
    │   └── ControladorJuego.java
    └── vista/
        ├── VistaJuego.java (interfaz)
        ├── VistaConsola.java, VistaVentana.java
        └── VentanaInicial.java, VentanaJuego.java
```

## Formato de los archivos de guardado

Todos los archivos son de texto plano con campos separados por `;`. Las líneas vacías o que empiezan por `#` se ignoran (comentarios). La lectura y escritura vive únicamente en `modelo/GestorArchivos.java`; las vistas nunca tocan archivos.

### Archivo de mazo (`datos/mazo1.txt`)

Una carta por línea, con tres tipos:

```text
POKEMON;nombre;tipo;psMaximos;costoRetirada;ataque1;costoEnergia1;dano1;ataque2;costoEnergia2;dano2
EVOLUCION;nombre;tipo;psMaximos;costoRetirada;ataque1;costoEnergia1;dano1;etapa;evolucionaDe
ENTRENADOR;nombre;tipo;efecto
```

- Si un Pokémon tiene un solo ataque, el segundo se escribe como `NINGUNO;0;0`.
- Ejemplo real:

```text
POKEMON;Pikachu;Electrico;60;1;Mordisco;1;20;NINGUNO;0;0
EVOLUCION;Charizard;Fuego;150;2;Giro Fuego;4;120;Fase 2;Charmeleon
ENTRENADOR;Pocion;Objeto;Cura 20 PS al Pokemon activo propio
```

Un mazo válido debe tener **exactamente 20 cartas**, **máximo 2 copias** por nombre de carta y **al menos 1 Pokémon básico**; si no, se lanza `MazoInvalidoException`.

### Archivo de partida guardada (`datos/partida_guardada1.txt`)

Guarda el estado completo de una partida en curso para retomarla exactamente donde iba (turno, banderas de turno, activos, PS, energías, banca, manos y mazos de ambos jugadores):

```text
ESTADO;turnoActual;energiaUsada;soporteUsado;primerTurnoJ1;primerTurnoJ2
J1;nombre;rondasGanadas
J1_ACTIVO;nombre;tipo;ps;psMaximos;costoRetirada;reduccionRetirada;energias;etapa;entroEsteTurno;evolucionoEsteTurno;ataque1;costo1;dano1;ataque2;costo2;dano2
J1_BANCA;cantidad
... (una línea por Pokémon en banca, mismo formato que el activo)
J1_MANO;cantidad
... (una línea por carta, formato de mazo)
J1_MAZO;cantidad
... (una línea por carta, formato de mazo)
J2;... (se repite todo para el segundo jugador)
```

Si un jugador no tiene Pokémon activo, la línea `Jx_ACTIVO;` termina en `NINGUNO`. Al cargar, el juego se reconstruye con el turno y las banderas guardadas, de modo que la partida continúa en el mismo estado en que se guardó.

## Excepciones propias

| Excepción | Se lanza cuando | Se maneja en |
|---|---|---|
| `MazoInvalidoException` | El mazo no cumple las reglas: no tiene 20 cartas, una carta supera las 2 copias permitidas o no incluye ningún Pokémon básico | `ControladorJuego` al crear una partida con mazo desde archivo |
| `ArchivoJuegoException` | Errores de persistencia: archivo inexistente, vacío, encabezado inválido, secciones o líneas incompletas, números corruptos o tipo de carta desconocido | `ControladorJuego` al guardar/cargar mazos y partidas |
| `JugadaInvalidaException` | Jugadas no permitidas: elegir un Pokémon no básico como inicial, índices fuera de rango, banca llena, adjuntar una segunda energía en el turno, evolucionar en el primer turno o sobre un Pokémon que entró/evolucionó este turno, atacar sin energía suficiente, etc. | `ControladorJuego` en cada acción del juego |

Todas son excepciones chequeadas que extienden `Exception`. El **modelo** las lanza donde ocurre el error y el **controlador** las atrapa para mostrarle al usuario un mensaje claro a través de la vista; el programa nunca se cae ante errores esperables. No se usan `catch` vacíos ni `catch (Exception e)` genéricos.

## Estructuras de datos utilizadas

| Estructura | Dónde se usa | Justificación |
|---|---|---|
| `Stack<Carta>` | `Mazo` | El mazo de un TCG es una pila: se roba la carta del tope (`pop`) y el orden interno importa. `Stack` expresa esa semántica directamente, mejor que un `ArrayList` con índices manuales |
| `HashMap<String, Integer>` | `Mazo.validarMazo()` | Conteo de copias por nombre de carta en tiempo constante por carta; con listas habría que recorrer el mazo completo por cada carta (O(n²)) |
| `HashMap<String, String>` | `Juego.tablaDebilidades` | Tabla de debilidades por tipo (Agua → Eléctrico, Fuego → Agua): consultar la debilidad de un tipo es un `get` O(1), en lugar de cadenas de `if/else`, y agregar una debilidad nueva es un solo `put` |
| `Queue<String>` (`LinkedList`) | `Juego.historialEventos` | Registro de eventos FIFO acotado a los últimos 10: `offer` agrega al final y `poll` saca el más viejo automáticamente al llenarse |
| `ArrayList` | `Jugador.mano`, `Jugador.banca` y listas temporales de `GestorArchivos` | Son colecciones recorridas por índice cuyo tamaño cambia (robar, jugar cartas, bajar a banca); no necesitan orden de pila, clave de mapa ni FIFO |
| Herencia y polimorfismo | `Carta` (abstracta) → `Pokemon`, `Entrenador`; `EvolucionPokemon extends Pokemon`; `Entrenador implements Activable` | Cada carta conoce su comportamiento; el juego la trata genéricamente como `Carta` y decide con `instanceof`, sin banderas de tipo |

## Reglas del juego implementadas

- Mano inicial de 5 cartas garantizando al menos 1 Pokémon básico (si no, se devuelve la mano al mazo, se baraja y se repite).
- Fase de preparación: cada jugador elige su Pokémon activo básico antes de iniciar.
- Por turno: 1 energía, 1 carta de Soporte, banca de máximo 2 Pokémon.
- Evoluciones: no en el primer turno ni sobre un Pokémon que entró o evolucionó en ese turno.
- Debilidades: +20 de daño (Eléctrico golpea más fuerte a Agua, Agua a Fuego).
- Cartas de Entrenador: Investigación del Profesor, Poción, Pokéball, Turbo Velocidad y Misty.