# Buscaminas en Consola (POO - Java)

Proyecto de Examen Práctico de **Programación Orientada a Objetos** — Universidad Politécnica Salesiana.  
Desarrollado de forma individual por **Alexander02GuaCAM** en **Java 25 (Eclipse)** aplicando **MVC**, **POO**, **TDD (JUnit 5)**, **Código Limpio (DRY y KISS)**, **manejo de excepciones** y **persistencia binaria**.

---

## Características del Juego

- **Tablero fijo de `10×10` casillas** (filas `A–J`, columnas `1–10`) con **10 minas** ubicadas aleatoriamente.
- **Representación en consola:**
  - `#` : Casilla cubierta.
  - `M` : Casilla marcada por el jugador como posible mina.
  - `V` : Espacio vacío seleccionado (0 minas adyacentes).
  - `1–8` : Número de minas adyacentes (incluyendo diagonales).
  - `X` : Ubicación de una mina (al descubrirla o finalizar la partida).
- **Expansión automática (*flood-fill*):** al descubrir una casilla vacía (`V`), se revelan automáticamente las casillas vacías adyacentes hasta encontrar bordes numéricos.
- **Guardado y carga de partida:** serialización binaria en `partidas/buscaminas.dat` para continuar una partida en otro momento.

---

## Arquitectura del Proyecto (MVC + POO)

```text
src/
├── app/
│   └── Main.java                         # Punto de entrada de la aplicación
├── controlador/
│   └── ControladorBuscaminas.java        # Coordinación del flujo MVC y manejo de errores
├── modelo/
│   ├── IRepresentable.java               # Interfaz para representación en consola
│   ├── Casilla.java                      # Clase abstracta base (encapsulamiento)
│   ├── CasillaMina.java                  # Subclase polimórfica para minas ('X')
│   ├── CasillaSegura.java                # Subclase polimórfica para casillas seguras ('V' / '1'-'8')
│   ├── EstadoJuego.java                  # Enum: EN_CURSO, GANADO, PERDIDO
│   ├── Jugador.java                      # Datos y estadísticas del jugador
│   ├── Partida.java                      # Contenedor serializable de Tablero + Jugador
│   └── Tablero.java                      # Lógica 10×10, minas, flood-fill y victoria/derrota
├── excepciones/
│   ├── CasillaYaDescubiertaException.java
│   ├── CasillaMarcadaException.java
│   └── CoordenadaInvalidaException.java
├── persistencia/
│   ├── IGestorPartida.java               # Interfaz de persistencia
│   └── GestorPersistenciaBinaria.java    # Serialización/deserialización binaria (.dat)
└── vista/
    └── VistaConsola.java                 # Renderizado del tablero y lectura de consola

test/
├── modelo/
│   ├── CasillaTest.java                  # Pruebas unitarias de polimorfismo y excepciones
│   ├── JugadorTest.java                  # Pruebas unitarias de Jugador
│   └── TableroTest.java                  # Pruebas unitarias de Tablero 10×10 y flood-fill
└── persistencia/
    └── GestorPersistenciaBinariaTest.java # Pruebas de guardado, carga y archivos corruptos
```

---

## Diagrama de Clases (UML)

```mermaid
classDiagram
    class IRepresentable {
        <<interface>>
        +obtenerSimbolo(revelarTodo: boolean) char
    }

    class Casilla {
        <<abstract>>
        -fila: int
        -columna: int
        -descubierta: boolean
        -marcada: boolean
        +alternarMarca() void
        +descubrir() void
        +esMina()* boolean
        +obtenerSimbolo(revelarTodo: boolean)* char
    }

    class CasillaMina {
        +esMina() boolean
        +obtenerSimbolo(revelarTodo: boolean) char
    }

    class CasillaSegura {
        -minasAdyacentes: int
        +getMinasAdyacentes() int
        +setMinasAdyacentes(minas: int) void
        +esMina() boolean
        +obtenerSimbolo(revelarTodo: boolean) char
    }

    class Tablero {
        +FILAS: int = 10
        +COLUMNAS: int = 10
        +TOTAL_MINAS: int = 10
        -casillas: Casilla[][]
        -estado: EstadoJuego
        +descubrirCasilla(f: int, c: int) EstadoJuego
        +alternarMarca(f: int, c: int) void
        +parsearCoordenada(entrada: String)$ int[]
    }

    class EstadoJuego {
        <<enumeration>>
        EN_CURSO
        GANADO
        PERDIDO
    }

    class Jugador {
        -nombre: String
        -movimientos: int
        -banderasColocadas: int
        +incrementarMovimientos() void
    }

    class Partida {
        -tablero: Tablero
        -jugador: Jugador
    }

    class IGestorPartida {
        <<interface>>
        +guardarPartida(partida: Partida, ruta: String) void
        +cargarPartida(ruta: String) Partida
        +existePartida(ruta: String) boolean
    }

    class GestorPersistenciaBinaria {
        +guardarPartida(partida: Partida, ruta: String) void
        +cargarPartida(ruta: String) Partida
        +existePartida(ruta: String) boolean
    }

    class VistaConsola {
        -scanner: Scanner
        +mostrarTablero(tablero: Tablero, jugador: Jugador, revelarTodo: boolean) void
        +mostrarMenuPrincipal() void
        +mostrarMenuAcciones() void
    }

    class ControladorBuscaminas {
        -vista: VistaConsola
        -gestorPartida: IGestorPartida
        -tablero: Tablero
        -jugador: Jugador
        +iniciar() void
    }

    class Main {
        +main(args: String[])$ void
    }

    IRepresentable <|.. Casilla
    Casilla <|-- CasillaMina
    Casilla <|-- CasillaSegura
    Tablero *-- Casilla
    Tablero --> EstadoJuego
    Partida o-- Tablero
    Partida o-- Jugador
    IGestorPartida <|.. GestorPersistenciaBinaria
    ControladorBuscaminas --> VistaConsola
    ControladorBuscaminas --> IGestorPartida
    ControladorBuscaminas --> Tablero
    ControladorBuscaminas --> Jugador
    ControladorBuscaminas ..> Partida
    Main ..> ControladorBuscaminas
```

---

## Instalación y Ejecución

### Requisitos
- **Java JDK 25** (o compatible con el proyecto configurado en Eclipse 2025).
- **Eclipse IDE** con soporte de **JUnit 5**.

### Pasos en Eclipse
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Alexander02GuaCAM/Buscaminas-POO.git
   ```
2. En Eclipse: `File` → `Import...` → `General` → `Existing Projects into Workspace` y seleccionar la carpeta `Buscaminas-POO`.
3. Para ejecutar el juego: clic derecho sobre `src/app/Main.java` → `Run As` → `Java Application`.
4. Para ejecutar las pruebas unitarias: clic derecho sobre la carpeta `test` → `Run As` → `JUnit Test`.

### Pasos por consola (Windows / PowerShell)
```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp bin app.Main
```

---

## Uso del Juego y Ejemplos de Ejecución

1. En el menú principal elige **`1`** para iniciar una nueva partida o **`2`** para cargar una partida guardada.
2. Ingresa tu nombre y selecciona una acción en cada turno:
   - **`1` Descubrir casilla:** ingresa una coordenada entre `A1` y `J10` (por ejemplo, `A5`).
   - **`2` Marcar / Desmarcar mina:** protege una casilla sospechosa colocándole `M`.
   - **`3` Guardar partida:** guarda el avance en `partidas/buscaminas.dat`.
   - **`4` Volver al menú principal.**

### Ejemplo de salida en consola

```text
--- MENU PRINCIPAL ---
1. Nueva partida
2. Cargar partida guardada
3. Salir
Elige una opcion: 1
Ingresa tu nombre: Alexander

Jugador: Alexander | Movimientos: 1 | Banderas: 1/10
     1   2   3   4   5   6   7   8   9   10
   +---+---+---+---+---+---+---+---+---+---+
 A | # | # | # | 1 | V | V | V | V | 1 | # |
   +---+---+---+---+---+---+---+---+---+---+
 B | # | M | # | 1 | V | V | V | V | 1 | # |
   +---+---+---+---+---+---+---+---+---+---+
...
```

### Manejo de Excepciones
- **`InputMismatchException`**: al ingresar texto en menús numéricos.
- **`ArrayIndexOutOfBoundsException`**: validación de índices fuera de rango `0–9`.
- **`CoordenadaInvalidaException`**: coordenadas mal formadas como `5M`, `K1` o `A11`.
- **`CasillaYaDescubiertaException`**: intento de descubrir o marcar una casilla ya revelada.
- **`CasillaMarcadaException`**: intento de descubrir una casilla protegida con bandera `M`.
- **`IOException` / `FileNotFoundException` / `ClassNotFoundException`**: errores al guardar o cargar archivos binarios.

---

## Metodología TDD y Código Limpio

- **TDD (Test-Driven Development):** las pruebas de `CasillaTest`, `JugadorTest` y `TableroTest` fueron creadas y validadas en fase **Roja** antes de implementar las clases del modelo (fase **Verde**), seguido de **Refactorización**.
- **Principios de Código Limpio:**
  - **DRY (*Don't Repeat Yourself*):** cálculo de vecinos y *flood-fill* mediante arreglo de desplazamientos `DESPLAZAMIENTOS`, conteos unificados con `Predicate<Casilla>`, y lectura segura centralizada en `ControladorBuscaminas`.
  - **KISS (*Keep It Simple, Stupid*):** clases enfocadas, métodos cortos con retorno temprano y separación estricta entre `modelo`, `vista`, `controlador`, `persistencia` y `excepciones`.
