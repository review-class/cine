# 3. Ejercicio 1 — Programa CineDAW: taquilla de una sala de cine

**CA cubiertos:** CA2.2, CA3.1, CA3.2, CA3.3, CA3.5, CA3.6, CA3.7, CA5.1, CA5.2

Guía **paso a paso** siguiendo exactamente el orden del enunciado para ir explicando y construyendo [CinemaBoxOffice.java](src/cinema/CinemaBoxOffice.java) (con archivos, funciones, constantes y variables en inglés).

## Estructura del proyecto y ejecución

```text
cine/
├── .gitignore
├── README.md
├── REFACTOR.md
└── src/
    ├── cinema/
    │   └── CinemaBoxOffice.java
    └── cinema/refactored/
        └── ...
```

Desde la carpeta `cine` (crea `out` la primera vez con `mkdir out`):

```shell
javac -encoding UTF-8 -d out -sourcepath src src/cinema/CinemaBoxOffice.java
java -cp out cinema.CinemaBoxOffice
```

> Si abres `cine` en IntelliJ IDEA, `src` ya está configurada como *Sources Root* y puedes ejecutar directamente `CinemaBoxOffice.main`.

---

## Antes de programar: pensar qué nos pide el ejercicio

Antes de escribir una sola línea de código, conviene leer el enunciado con la alumna y responder a cinco preguntas clave para entender el mapa completo del programa:

### 1. ¿Qué tiene que recordar el programa mientras está en marcha? (Estado)
Solo necesitamos **tres variables** que vivan durante toda la ejecución en `main`:
- `hall` (`String`): 48 caracteres (`'-'` libre, `'X'` ocupada) que representan las `6 × 8` butacas sin usar arrays.
- `ticketsSold` (`int`): cuántas entradas se han vendido hasta el momento.
- `totalRevenueCents` (`int`): cuánto dinero se lleva recaudado, guardado en **céntimos** (`850` en vez de `8.50`) para evitar errores de decimales.

### 2. ¿Qué valores son fijos y nunca cambian? (Constantes)
Las reglas del cine: `6` filas (`A`–`F`), `8` butacas por fila, pasillo tras la butaca `4`, los símbolos `'-'` y `'X'`, las tres tarifas (`5,00 €`, `6,00 €`, `8,50 €`), el descuento del miércoles (`30 %`) y el suplemento de fin de semana (`1,50 €`). Todo esto irá arriba como constantes (`private static final`).

### 3. ¿Qué acciones tiene que poder hacer el usuario? (El menú)
El programa se repite en un bucle hasta que se elige `0`:
- **1. Ver sala:** pintar el `String` de 48 caracteres como una cuadrícula de 6 filas por 8 columnas con pasillo central.
- **2. Comprar entrada:** comprobar que queda sitio → pedir fila y butaca válidas → comprobar que está libre → pedir edad y día → calcular precio → marcar la butaca como `'X'` y actualizar contadores.
- **3. Estadísticas:** mostrar entradas vendidas, recaudación, cuántas butacas hay ocupadas/libres y el porcentaje de ocupación.
- **0. Salir:** despedirse mostrando cuántas entradas se vendieron y cerrar el `Scanner`.

### 4. ¿Qué puede salir mal si el usuario se equivoca? (Validaciones)
- Escribir texto donde esperamos un número (`"hola"` en el menú, `"cinco"` en la butaca) → controlar `InputMismatchException` con `try-catch` y limpiar el `Scanner`.
- Introducir valores fuera de rango (fila `"g"`, `"AB"` o vacía; butaca `0` o `9`; edad negativa; día `8`) → repetir con `while` o `do-while` hasta recibir un dato válido.
- Intentar comprar con la sala llena o en una butaca ya ocupada → avisar y volver al menú sin cobrar nada (y en la ampliación 3.7, sugerir otra libre de la misma fila).

### 5. ¿Qué conceptos clave de Java vamos a necesitar?
- `String` inmutable (`charAt`, `substring`, `indexOf`, `trim`, `toUpperCase`).
- Aritmética con `char` (`row - 'A'`) y con enteros (`/` y `%` para euros y céntimos, `(double)` y `Math.round` para porcentajes y descuentos).
- Control de flujo: `do-while`, `while`, `for` anidados, `continue`, `if / else if / else`, `switch` agrupado sin `break`, operador ternario y `try-catch`.

> **Consejo para empezar en clase:** aunque el enunciado presenta primero la sala y el menú antes del apartado `3.1`, al escribir el código en el editor conviene declarar primero las constantes de `3.1` para que todo compile desde el primer minuto.

---

## Planteamiento inicial: la sala en un `String` y el menú

Antes de entrar en las opciones, planteamos tres piezas base:

### 1. Inicializar `hall` con un bucle `for` de 48 guiones

Como todavía no hemos visto arrays, guardamos las `6 × 8 = 48` butacas en un único `String` (`'-'` libre, `'X'` ocupada) concatenando 48 guiones al arrancar:

```java
private static String initializeHall() {
    String hall = "";
    for (int index = 0; index < TOTAL_SEATS; index++) {
        hall += FREE_SEAT;
    }
    return hall;
}
```

### 2. Las tres operaciones sobre `hall`

- **Calcular la posición (`0..47`)**: como los `char` son consecutivos (`'A' - 'A' = 0`, `'B' - 'A' = 1` ... `'F' - 'A' = 5`), cada fila ocupa un bloque de 8 posiciones (`A1 → 0`, `A2 → 1`, `C5 → 20`, `F8 → 47`).
- **Consultar** con `charAt(seatPosition)`.
- **Ocupar** construyendo un nuevo `String` con `substring`.

```java
private static int getSeatPosition(char row, int seatNumber) {
    return (row - FIRST_ROW) * SEATS_PER_ROW + (seatNumber - 1);
}

private static boolean isSeatOccupied(String hall, int seatPosition) {
    return hall.charAt(seatPosition) == OCCUPIED_SEAT;
}

private static String occupySeat(String hall, int seatPosition) {
    return hall.substring(0, seatPosition) + OCCUPIED_SEAT + hall.substring(seatPosition + 1);
}
```

### 3. El menú principal y el esqueleto de `main`

Usamos `do-while (option != 0)` para que el menú se muestre al menos una vez y se repita hasta elegir `0`:

```java
private static void printMenu() {
    System.out.println("===== CineDAW =====");
    System.out.println("1. Ver sala");
    System.out.println("2. Comprar entrada");
    System.out.println("3. Estadísticas");
    System.out.println("0. Salir");
    System.out.print("Elige una opción: ");
}
```

```java
public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    String hall = initializeHall();
    int ticketsSold = 0;
    int totalRevenueCents = 0;
    int option;

    do {
        printMenu();
        option = readMenuOption(scanner);

        switch (option) {
            case 1:
                displayHall(hall);
                break;
            case 2:
                // Ver apartado 3.3
                break;
            case 3:
                displayStatistics(hall, ticketsSold, totalRevenueCents);
                break;
            case 0:
                // Ver apartado 3.5
                break;
            default:
                System.out.println("Opción no válida.");
                break;
        }
        System.out.println();
    } while (option != 0);

    scanner.close();
}
```

---

## 3.1. Requisitos generales

### 1. Declarar las constantes

Se declaran con `private static final` al principio de `CinemaBoxOffice` para no repetir números ni caracteres fijos por el código:

```java
// Constantes de estructura de la sala
private static final int ROWS = 6;
private static final int SEATS_PER_ROW = 8;
private static final int TOTAL_SEATS = ROWS * SEATS_PER_ROW;
private static final char FIRST_ROW = 'A';
private static final char LAST_ROW = 'F';
private static final int AISLE_AFTER_SEAT = 4;

// Caracteres que representan el estado de cada butaca
private static final char FREE_SEAT = '-';
private static final char OCCUPIED_SEAT = 'X';

// Precios base e importes en céntimos (8,50 € = 850)
private static final int CHILD_PRICE_CENTS = 500;
private static final int SENIOR_PRICE_CENTS = 600;
private static final int GENERAL_PRICE_CENTS = 850;
private static final int WEEKEND_SURCHARGE_CENTS = 150;
private static final int WEDNESDAY_DISCOUNT_PERCENT = 30;

// Límites de edad y días de la semana
private static final int MIN_AGE = 0;
private static final int MAX_AGE = 120;
private static final int CHILD_AGE_LIMIT = 12;
private static final int SENIOR_MIN_AGE = 65;
private static final int MIN_DAY = 1;
private static final int MAX_DAY = 7;
```

### 2. Importes en céntimos y en variables `int`

Guardamos `5,00 €` como `500`, `6,00 €` como `600`, `8,50 €` como `850` y `1,50 €` como `150`.
**Qué explicar:** usar `int` en céntimos evita los pequeños errores de precisión de `double` al sumar dinero (`0.1 + 0.2 = 0.30000000000000004`).

### 3. Mostrar los importes con formato de euros (`/`, `%` y ternario)

- División entera `/` → euros (`420 / 100 = 4`).
- Resto `%` → céntimos (`420 % 100 = 20`).
- Operador ternario → añade un `"0"` delante cuando los céntimos son menores que `10` (por ejemplo, `505` → `5` euros y `5` céntimos → `"5,05 €"`, y `1000` → `"10,00 €"`).

```java
private static String formatEuros(int cents) {
    int euros = cents / 100;
    int remainingCents = cents % 100;
    String formattedCents = (remainingCents < 10 ? "0" : "") + remainingCents;
    return euros + "," + formattedCents + " €";
}
```

### 4. Leer la opción del menú con `nextInt()` y `try-catch (InputMismatchException)`

- Si el usuario escribe un entero, limpiamos el salto de línea pendiente con `scanner.nextLine()` y devolvemos `option`.
- Si escribe texto (como `"hola"`), salta al `catch`, descartamos esa línea con `scanner.nextLine()` (evitando un bucle infinito) y devolvemos `-1`, que en el `switch` de `main` entra en `default` y muestra `"Opción no válida."`.

```java
private static int readMenuOption(Scanner scanner) {
    try {
        int option = scanner.nextInt();
        scanner.nextLine(); // Limpia el salto de línea pendiente tras nextInt().
        return option;
    } catch (InputMismatchException exception) {
        scanner.nextLine(); // Descarta el texto inválido introducido.
        return -1;
    }
}
```

### 5. Comentario sobre la inmutabilidad de `String`

En el momento de ocupar la butaca (dentro de `case 2:` en `main`), explicamos por qué debemos volver a asignar el resultado a `hall`:

```java
// Los String en Java son inmutables: substring() y '+' no modifican la cadena
// original, sino que crean un nuevo String con 'X' en la posición elegida.
// Por eso es obligatorio volver a asignar el resultado a la variable hall.
hall = occupySeat(hall, seatPosition);
```

---

## 3.2. Opción 1 — Ver sala

**Qué explicar:**
- Dos bucles `for` anidados:
  - El externo recorre las filas con una variable `char` (`row = 'A'; row <= 'F'; row++`).
  - El interno recorre las butacas de `1` a `8`.
- Tras imprimir la butaca `4` (`AISLE_AFTER_SEAT`), imprimimos tres espacios (`"   "`) para dibujar el pasillo central.

```java
private static void displayHall(String hall) {
    System.out.println("     P A N T A L L A");
    System.out.println("   1 2 3 4   5 6 7 8");

    for (char row = FIRST_ROW; row <= LAST_ROW; row++) {
        System.out.print(row + "  ");
        for (int seatNumber = 1; seatNumber <= SEATS_PER_ROW; seatNumber++) {
            int seatPosition = getSeatPosition(row, seatNumber);
            System.out.print(hall.charAt(seatPosition));

            if (seatNumber == AISLE_AFTER_SEAT) {
                System.out.print("   ");
            } else if (seatNumber < SEATS_PER_ROW) {
                System.out.print(" ");
            }
        }
        System.out.println();
    }

    System.out.println("(" + FREE_SEAT + " libre, " + OCCUPIED_SEAT + " ocupada)");
}
```

**Ejemplo de salida (con A1, C5 y F8 ocupadas):**

```text
     P A N T A L L A
   1 2 3 4   5 6 7 8
A  X - - -   - - - -
B  - - - -   - - - -
C  - - - -   X - - -
D  - - - -   - - - -
E  - - - -   - - - -
F  - - - -   - - - X
(- libre, X ocupada)
```

---

## 3.3. Opción 2 — Comprar entrada

Seguimos los **8 pasos** exactamente en el orden del enunciado:

### Paso 1. Comprobar si la sala está completa con `indexOf()`

`hall.indexOf(FREE_SEAT)` devuelve la posición del primer `'-'`, o `-1` si ya no queda ninguno libre:

```java
private static boolean isHallFull(String hall) {
    return hall.indexOf(FREE_SEAT) == -1;
}
```

Si `isHallFull(hall)` es `true`, avisamos y salimos del `case 2` con `break` para volver al menú.

### Paso 2. Pedir y validar la fila con `nextLine()` y un bucle `while`

- Aplicamos `trim()` y `toUpperCase()` para admitir espacios o minúsculas (`"c"` → `"C"`).
- Comprobamos **primero** `input.length() == 1` antes de `input.charAt(0)` para que una entrada vacía (`""`) no lance `StringIndexOutOfBoundsException` (cortocircuito de `&&`).

```java
private static char readRow(Scanner scanner) {
    char row = ' ';
    boolean isValid = false;

    while (!isValid) {
        System.out.print("Fila (" + FIRST_ROW + "-" + LAST_ROW + "): ");
        String input = scanner.nextLine().trim().toUpperCase();

        if (input.length() == 1 && input.charAt(0) >= FIRST_ROW && input.charAt(0) <= LAST_ROW) {
            row = input.charAt(0);
            isValid = true;
        } else {
            System.out.println("Fila no válida. Debe ser una letra entre " + FIRST_ROW + " y " + LAST_ROW + ".");
        }
    }
    return row;
}
```

### Paso 3. Pedir la butaca con `nextInt()` dentro de `do-while` y `try-catch`

Repite mientras el valor no esté entre `1` y `8`. Si se introduce texto (`"cinco"`), captura `InputMismatchException`, limpia el buffer y reinicia `seatNumber = 0` para seguir repitiendo:

```java
private static int readSeatNumber(Scanner scanner) {
    int seatNumber = 0;

    do {
        System.out.print("Butaca (1-" + SEATS_PER_ROW + "): ");
        try {
            seatNumber = scanner.nextInt();
            scanner.nextLine();
            if (seatNumber < 1 || seatNumber > SEATS_PER_ROW) {
                System.out.println("Butaca no válida. Debe ser un número entre 1 y " + SEATS_PER_ROW + ".");
            }
        } catch (InputMismatchException exception) {
            scanner.nextLine();
            System.out.println("Debes introducir un número entero.");
            seatNumber = 0;
        }
    } while (seatNumber < 1 || seatNumber > SEATS_PER_ROW);

    return seatNumber;
}
```

### Paso 4. Comprobar si la butaca ya está ocupada

Calculamos `seatPosition = getSeatPosition(row, seatNumber)` y comprobamos `isSeatOccupied(hall, seatPosition)`. Si está ocupada, avisamos, mostramos la sugerencia de la ampliación (ver apartado 3.7) y volvemos al menú con `break`:

```java
if (isSeatOccupied(hall, seatPosition)) {
    System.out.println("La butaca " + row + seatNumber + " ya está ocupada.");
    suggestFreeSeatInRow(hall, row);
    break;
}
```

### Paso 5. Pedir la edad (`0..120`) y calcular el precio base con `if / else if / else`

Fíjate en que `age` se inicializa a `-1` porque `0` es una edad válida:

```java
private static int readAge(Scanner scanner) {
    int age = -1;

    do {
        System.out.print("Edad del espectador: ");
        try {
            age = scanner.nextInt();
            scanner.nextLine();
            if (age < MIN_AGE || age > MAX_AGE) {
                System.out.println("Edad no válida. Debe estar entre " + MIN_AGE + " y " + MAX_AGE + ".");
            }
        } catch (InputMismatchException exception) {
            scanner.nextLine();
            System.out.println("Debes introducir un número entero.");
            age = -1;
        }
    } while (age < MIN_AGE || age > MAX_AGE);

    return age;
}

private static int calculateBasePrice(int age) {
    if (age < CHILD_AGE_LIMIT) {
        return CHILD_PRICE_CENTS;
    } else if (age >= SENIOR_MIN_AGE) {
        return SENIOR_PRICE_CENTS;
    } else {
        return GENERAL_PRICE_CENTS;
    }
}

private static String getFareName(int age) {
    if (age < CHILD_AGE_LIMIT) {
        return "infantil";
    } else if (age >= SENIOR_MIN_AGE) {
        return "senior";
    } else {
        return "general";
    }
}
```

### Paso 6. Pedir el día de la semana (`1..7`) y aplicar `switch` agrupando casos sin `break`

- **Casos `1, 2, 4, 5`:** comparten bloque sin `break` entre ellos → mantienen el precio base.
- **Caso `3` (miércoles):** 30 % de descuento usando `Math.round(...)` y casting `(int)`. Dividimos entre `100.0` (con decimal) para no perder precisión en la división entera.
  - Ejemplo senior (`600`): `(int) Math.round(600 * 30 / 100.0)` = `180` → `600 - 180 = 420` (`4,20 €`).
- **Casos `6, 7` (fin de semana):** comparten bloque sin `break` entre ellos → suman `150` céntimos (`+1,50 €`).
  - Ejemplo general (`850`): `850 + 150 = 1000` (`10,00 €`).

```java
private static int readDayOfWeek(Scanner scanner) {
    int dayOfWeek = 0;

    do {
        System.out.print("Día de la semana (1=lunes ... 7=domingo): ");
        try {
            dayOfWeek = scanner.nextInt();
            scanner.nextLine();
            if (dayOfWeek < MIN_DAY || dayOfWeek > MAX_DAY) {
                System.out.println("Día no válido. Debe ser un número entre " + MIN_DAY + " y " + MAX_DAY + ".");
            }
        } catch (InputMismatchException exception) {
            scanner.nextLine();
            System.out.println("Debes introducir un número entero.");
            dayOfWeek = 0;
        }
    } while (dayOfWeek < MIN_DAY || dayOfWeek > MAX_DAY);

    return dayOfWeek;
}

private static int applyDayAdjustment(int basePriceCents, int dayOfWeek) {
    int finalPriceCents = basePriceCents;

    switch (dayOfWeek) {
        case 1:
        case 2:
        case 4:
        case 5:
            // Lunes, martes, jueves y viernes: se mantiene el precio base.
            break;
        case 3:
            // Miércoles, día del espectador: 30 % de descuento con Math.round y casting a int.
            int discountCents = (int) Math.round(basePriceCents * WEDNESDAY_DISCOUNT_PERCENT / 100.0);
            finalPriceCents = basePriceCents - discountCents;
            System.out.println("Miércoles, día del espectador: -" + WEDNESDAY_DISCOUNT_PERCENT + " %");
            break;
        case 6:
        case 7:
            // Sábado y domingo: suplemento de fin de semana.
            finalPriceCents = basePriceCents + WEEKEND_SURCHARGE_CENTS;
            System.out.println("Fin de semana: +" + formatEuros(WEEKEND_SURCHARGE_CENTS));
            break;
        default:
            break;
    }

    return finalPriceCents;
}
```

### Pasos 7 y 8. Mostrar tarifa y total, ocupar la butaca y actualizar contadores

Uniendo todos los pasos del 1 al 8 en el `case 2:` de `main`:

```java
case 2:
    if (isHallFull(hall)) {
        System.out.println("La sala está completa. No quedan butacas libres.");
        break;
    }

    char row = readRow(scanner);
    int seatNumber = readSeatNumber(scanner);
    int seatPosition = getSeatPosition(row, seatNumber);

    if (isSeatOccupied(hall, seatPosition)) {
        System.out.println("La butaca " + row + seatNumber + " ya está ocupada.");
        suggestFreeSeatInRow(hall, row);
        break;
    }

    int age = readAge(scanner);
    int basePriceCents = calculateBasePrice(age);
    String fareName = getFareName(age);

    int dayOfWeek = readDayOfWeek(scanner);
    System.out.println("Tarifa: " + fareName);
    int finalPriceCents = applyDayAdjustment(basePriceCents, dayOfWeek);
    System.out.println("Total a pagar: " + formatEuros(finalPriceCents));

    // Los String en Java son inmutables: substring() y '+' no modifican la cadena
    // original, sino que crean un nuevo String con 'X' en la posición elegida.
    // Por eso es obligatorio volver a asignar el resultado a la variable hall.
    hall = occupySeat(hall, seatPosition);
    ticketsSold++;
    totalRevenueCents += finalPriceCents;
    System.out.println("Entrada vendida: fila " + row + ", butaca " + seatNumber + ".");
    break;
```

---

## 3.4. Opción 3 — Estadísticas

Desglosado en las tres viñetas del enunciado:

1. **Entradas vendidas (con ternario) y recaudación total:** `(ticketsSold == 1) ? "entrada" : "entradas"` elige singular o plural; `formatEuros(totalRevenueCents)` formatea la recaudación.
2. **Butacas ocupadas y libres (`for` + `continue`):** recorremos los 48 caracteres de `hall`; si el carácter es `'-'`, `continue` salta a la siguiente iteración sin contarla. Las libres son `TOTAL_SEATS - occupiedSeats`.
3. **Porcentaje de ocupación con 2 decimales (`(double)` + `Math.round`):** el casting `(double)` evita que `3 / 48` dé `0` por división entera; multiplicamos por `100.0`, redondeamos con `Math.round` y dividimos entre `100.0`.

```java
private static void displayStatistics(String hall, int ticketsSold, int totalRevenueCents) {
    String ticketWord = (ticketsSold == 1) ? "entrada" : "entradas";
    System.out.println("Entradas vendidas: " + ticketsSold + " " + ticketWord);
    System.out.println("Recaudación: " + formatEuros(totalRevenueCents));

    int occupiedSeats = 0;
    for (int index = 0; index < hall.length(); index++) {
        if (hall.charAt(index) == FREE_SEAT) {
            continue;
        }
        occupiedSeats++;
    }

    int freeSeats = TOTAL_SEATS - occupiedSeats;
    System.out.println("Butacas ocupadas: " + occupiedSeats + " | libres: " + freeSeats);

    double occupancyPercentage = Math.round(((double) occupiedSeats * 100.0 / TOTAL_SEATS) * 100.0) / 100.0;
    System.out.println("Ocupación: " + String.format(Locale.US, "%.2f", occupancyPercentage) + " %");
}
```

**Ejemplo tras vender 3 entradas de 4,20 €, 10,00 € y 5,00 €:**

```text
Entradas vendidas: 3 entradas
Recaudación: 19,20 €
Butacas ocupadas: 3 | libres: 45
Ocupación: 6.25 %
```

---

## 3.5. Opción 0 — Salir

En el `case 0:` mostramos la despedida con las entradas vendidas (también usando el ternario para singular/plural), salimos del `do-while` y cerramos el `Scanner`:

```java
case 0:
    String ticketWord = (ticketsSold == 1) ? "entrada" : "entradas";
    System.out.println("Gracias por usar CineDAW. Total vendido: " + ticketsSold + " " + ticketWord + ".");
    break;
```

Y justo después de cerrar el `do-while`:

```java
scanner.close();
```

---

## 3.6. Casos de prueba

Prueba el programa con todos los casos indicados en el enunciado:

| Caso del enunciado | Qué introducir | Resultado esperado |
| --- | --- | --- |
| Opción `"hola"` y opción `9` en el menú | `hola`, luego `9` | Muestra `Opción no válida.` y vuelve al menú |
| Fila `"g"`, `"AB"` y vacía; butaca `"cinco"`, `0` y `9` | En opción `2`: `g`, `AB`, Enter → `c`; luego `cinco`, `0`, `9` → `5` | Rechaza las entradas inválidas y acepta `C5` |
| Comprar dos veces la misma butaca | Comprar `A1` y volver a pedir `A1` | Avisa de que `A1` está ocupada (y sugiere `A2`) |
| 70 años en miércoles y 30 años en sábado | `70` + día `3`; `30` + día `6` | Senior `-30 %` → `4,20 €`; General `+1,50 €` → `10,00 €` |
| Comprar `A1` y `F8` y ver sala | Comprar `A1` y `F8` → opción `1` | `X` en la primera posición (`A1`) y en la última (`F8`) |
| Estadísticas sin ninguna venta | Opción `3` al empezar | `0 entradas`, `0,00 €`, `0 \| libres: 48`, `0.00 %` |

---

## 3.7. Ampliación opcional

Cuando la butaca elegida en la opción 2 ya está ocupada, sugerimos la primera butaca libre **de esa misma fila**:

1. Calculamos el inicio de la fila (`rowStart = (row - FIRST_ROW) * SEATS_PER_ROW`) y su límite final (`rowEnd = rowStart + SEATS_PER_ROW`).
2. Buscamos el primer `'-'` desde `rowStart` con la sobrecarga `hall.indexOf(FREE_SEAT, rowStart)`.
3. **Comprobación clave:** como `indexOf` sigue buscando hasta el final de los 48 caracteres, comprobamos `firstFreePosition != -1 && firstFreePosition < rowEnd` para asegurarnos de que el resultado **no se sale de la fila**.
4. Convertimos ese índice al número de butaca (`1..8`) con `(firstFreePosition - rowStart) + 1`.

```java
private static void suggestFreeSeatInRow(String hall, char row) {
    int rowStart = (row - FIRST_ROW) * SEATS_PER_ROW;
    int rowEnd = rowStart + SEATS_PER_ROW;
    int firstFreePosition = hall.indexOf(FREE_SEAT, rowStart);

    if (firstFreePosition != -1 && firstFreePosition < rowEnd) {
        int suggestedSeat = (firstFreePosition - rowStart) + 1;
        System.out.println("Sugerencia: la primera butaca libre en la fila " + row + " es la " + row + suggestedSeat + ".");
    } else {
        System.out.println("No quedan butacas libres en la fila " + row + ".");
    }
}
```

---

## Siguiente paso: versión refactorizada

Cuando la alumna ya entienda esta primera versión y la tenga funcionando, puedes enseñarle cómo dejar el mismo código mucho más limpio (sin duplicados y dividido en clases pequeñas) en el paquete `cinema.refactored` siguiendo la guía [REFACTOR.md](REFACTOR.md).
