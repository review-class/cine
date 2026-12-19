# CineDAW — Guía de refactorización (antes y después)

Esta guía compara la versión inicial en [cinema/CinemaBoxOffice.java](src/cinema/CinemaBoxOffice.java) con la versión refactorizada en el paquete `cinema.refactored`.

**Regla de oro del refactor:** el programa sigue haciendo **exactamente lo mismo** por fuera (mismo menú, mismos mensajes, mismos cálculos y mismo `String` de 48 caracteres), pero por dentro es mucho más limpio, legible y fácil de mantener.

## Estructura comparada

```text
cine/src/
├── cinema/                          ← Versión original (todo en 1 archivo, ~275 líneas)
│   └── CinemaBoxOffice.java
└── cinema/refactored/               ← Versión refactorizada (4 clases pequeñas y claras)
    ├── CinemaBoxOffice.java         ← Coordina el menú y el flujo de taquilla
    ├── CinemaHall.java              ← Gestiona el String de 48 butacas y su dibujo
    ├── TicketPricing.java           ← Reglas de tarifas, descuentos y formato de euros
    └── ConsoleInput.java            ← Lectura y validación con Scanner
```

## Cómo compilar y ejecutar la versión refactorizada

Desde la carpeta `cine` (crea `out` la primera vez con `mkdir out`):

```shell
javac -encoding UTF-8 -d out -sourcepath src src/cinema/refactored/CinemaBoxOffice.java
java -cp out cinema.refactored.CinemaBoxOffice
```

---

## Los 6 refactors paso a paso (qué mejorar y por qué)

### Refactor 1. Eliminar código duplicado al leer enteros (`DRY`)

**Problema en la versión original:** teníamos tres métodos casi idénticos (`readSeatNumber`, `readAge` y `readDayOfWeek`) que repetían exactamente el mismo bucle `do-while` y el mismo `try-catch (InputMismatchException)`. Si queríamos cambiar un mensaje de error o corregir un bug de `Scanner`, había que tocarlo en tres sitios.

**Solución en [ConsoleInput.java](src/cinema/refactored/ConsoleInput.java):** crear un único método reutilizable `readIntInRange(...)` que recibe por parámetro lo único que cambia (el texto de petición, el mínimo, el máximo y el mensaje de error):

```java
public int readIntInRange(String prompt, int min, int max, String outOfRangeMessage) {
    int value = min - 1;

    do {
        System.out.print(prompt);
        try {
            value = scanner.nextInt();
            scanner.nextLine();
            if (value < min || value > max) {
                System.out.println(outOfRangeMessage);
            }
        } catch (InputMismatchException exception) {
            scanner.nextLine();
            System.out.println("Debes introducir un número entero.");
            value = min - 1;
        }
    } while (value < min || value > max);

    return value;
}
```

Ahora pedir la butaca, la edad o el día es simplemente una llamada:

```java
int age = input.readIntInRange(
        "Edad del espectador: ",
        TicketPricing.MIN_AGE,
        TicketPricing.MAX_AGE,
        "Edad no válida. Debe estar entre " + TicketPricing.MIN_AGE + " y " + TicketPricing.MAX_AGE + "."
);
```

> **Qué enseñar:** si copias y pegas un bloque de código tres veces cambiando solo dos números y un texto, es una señal clara de que necesitas un método con parámetros (*Don't Repeat Yourself*).

---

### Refactor 2. Separar responsabilidades en clases pequeñas (`SRP`)

**Problema en la versión original:** `CinemaBoxOffice` hacía demasiado: leía del teclado, manipulaba el `String` de butacas, dibujaba la sala, calculaba precios y descuentos, formateaba euros y llevaba el menú.

**Solución:** aplicar el **Principio de Responsabilidad Única (SRP)**, dando a cada clase un único motivo para cambiar:

| Clase | Responsabilidad única |
| --- | --- |
| [ConsoleInput.java](src/cinema/refactored/ConsoleInput.java) | Leer y validar datos del usuario por teclado. |
| [CinemaHall.java](src/cinema/refactored/CinemaHall.java) | Guardar y manipular el `String seats` de 48 caracteres, calcular ocupación y dibujar la sala. |
| [TicketPricing.java](src/cinema/refactored/TicketPricing.java) | Calcular tarifa base, descuentos/suplementos y formatear céntimos a euros. |
| [CinemaBoxOffice.java](src/cinema/refactored/CinemaBoxOffice.java) | Mostrar el menú y coordinar las piezas anteriores. |

> **Qué enseñar:** si mañana el cine cambia los precios, solo abres `TicketPricing.java`. Si cambia cómo se guarda la sala (por ejemplo, pasar el día de mañana de `String` a un array `char[][]`), solo tocas `CinemaHall.java` sin romper el resto del programa.

---

### Refactor 3. Encapsular el estado de la sala (`CinemaHall`)

**Problema en la versión original:** la variable `String hall` viajaba como parámetro por casi todos los métodos (`displayHall(hall)`, `isHallFull(hall)`, `isSeatOccupied(hall, seatPosition)`, `occupySeat(hall, seatPosition)`), y además `main` tenía que conocer la fórmula de `getSeatPosition(row, seatNumber)` para operar con ella.

**Solución en [CinemaHall.java](src/cinema/refactored/CinemaHall.java):** la variable `private String seats` vive escondida dentro de `CinemaHall` y el resto del código trabaja directamente con fila y butaca:

```java
// Antes (en cinema/CinemaBoxOffice.java):
int seatPosition = getSeatPosition(row, seatNumber);
if (isSeatOccupied(hall, seatPosition)) { ... }
hall = occupySeat(hall, seatPosition);

// Después (en cinema/refactored/CinemaBoxOffice.java):
if (hall.isSeatOccupied(row, seatNumber)) { ... }
hall.occupySeat(row, seatNumber);
```

> **Qué enseñar:** `CinemaBoxOffice` ya no necesita saber *cómo* se calculan las posiciones ni que por debajo es un `String` de 48 caracteres; simplemente le pide acciones a `hall`.

---

### Refactor 4. Sacar el `case 2` largo fuera de `main` (*Extract Method*)

**Problema en la versión original:** el `case 2` dentro del `switch` de `main` ocupaba más de 30 líneas, dificultando ver de un vistazo la estructura general del menú.

**Solución en [CinemaBoxOffice.java](src/cinema/refactored/CinemaBoxOffice.java):** extraer toda la compra a un método `buyTicket()`, y usar constantes con nombre para las opciones del menú (`OPTION_VIEW_HALL`, `OPTION_BUY_TICKET`, `OPTION_STATISTICS`, `OPTION_EXIT`):

```java
switch (option) {
    case OPTION_VIEW_HALL:
        hall.display();
        break;
    case OPTION_BUY_TICKET:
        buyTicket();
        break;
    case OPTION_STATISTICS:
        displayStatistics();
        break;
    case OPTION_EXIT:
        System.out.println("Gracias por usar CineDAW. Total vendido: " + formatTicketCount(ticketsSold) + ".");
        break;
    default:
        System.out.println("Opción no válida.");
        break;
}
```

Además, en `buyTicket()` usamos **salidas tempranas (`return`)** cuando la sala está llena o la butaca ya está ocupada, evitando anidar muchos `if / else`.

---

### Refactor 5. Separar el cálculo puro de la impresión por consola (`TicketPricing`)

**Problema en la versión original:** el método `applyDayAdjustment` hacía dos cosas mezcladas: calculaba el precio final **y** hacía `System.out.println(...)` del descuento o suplemento. Además usaba números mágicos (`case 1:`, `case 3:`, `case 6:`).

**Solución en [TicketPricing.java](src/cinema/refactored/TicketPricing.java):**
1. Sustituir los números de día por constantes legibles (`MONDAY`..`SUNDAY`).
2. Dejar `applyDayAdjustment(basePriceCents, dayOfWeek)` como un cálculo puro que solo devuelve el precio final, y separar el mensaje explicativo en `getDayAdjustmentMessage(dayOfWeek)`.

```java
switch (dayOfWeek) {
    case MONDAY:
    case TUESDAY:
    case THURSDAY:
    case FRIDAY:
        return basePriceCents;
    case WEDNESDAY:
        int discountCents = (int) Math.round(basePriceCents * WEDNESDAY_DISCOUNT_PERCENT / 100.0);
        return basePriceCents - discountCents;
    case SATURDAY:
    case SUNDAY:
        return basePriceCents + WEEKEND_SURCHARGE_CENTS;
    default:
        return basePriceCents;
}
```

> **Qué enseñar:** una función que calcula un precio no debería imprimir en consola; así puede reutilizarse en pruebas automáticas, una web o una aplicación de escritorio sin efectos secundarios.

---

### Refactor 6. Reutilizar el formato singular/plural (`formatTicketCount`)

**Problema en la versión original:** el operador ternario `(ticketsSold == 1) ? "entrada" : "entradas"` estaba escrito dos veces (una en `case 0` al salir y otra en `displayStatistics`).

**Solución en [CinemaBoxOffice.java](src/cinema/refactored/CinemaBoxOffice.java):** extraer un pequeño método auxiliar:

```java
private String formatTicketCount(int count) {
    String ticketWord = (count == 1) ? "entrada" : "entradas";
    return count + " " + ticketWord;
}
```

---

## Resumen para repasar con la alumna

1. **Primero haz que funcione** (versión `cinema.CinemaBoxOffice`, siguiendo [README.md](README.md)).
2. **Después limpia el código** (versión `cinema.refactored`, sin romper ningún caso de prueba):
   - Busca bloques repetidos → extrae un método común (`readIntInRange`, `formatTicketCount`).
   - Busca métodos demasiado largos → divide en métodos con nombre claro (`buyTicket`, `displayRowSuggestion`).
   - Busca números mágicos → conviértelos en constantes (`MONDAY`, `OPTION_BUY_TICKET`).
   - Busca clases que hacen demasiadas cosas → separa en clases pequeñas con una sola responsabilidad (`ConsoleInput`, `CinemaHall`, `TicketPricing`, `CinemaBoxOffice`).
