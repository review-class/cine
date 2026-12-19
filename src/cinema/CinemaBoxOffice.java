package cinema;

import java.util.InputMismatchException;
import java.util.Locale;
import java.util.Scanner;

public class CinemaBoxOffice {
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
                case 3:
                    displayStatistics(hall, ticketsSold, totalRevenueCents);
                    break;
                case 0:
                    String ticketWord = (ticketsSold == 1) ? "entrada" : "entradas";
                    System.out.println("Gracias por usar CineDAW. Total vendido: " + ticketsSold + " " + ticketWord + ".");
                    break;
                default:
                    System.out.println("Opción no válida.");
                    break;
            }
            System.out.println();
        } while (option != 0);

        scanner.close();
    }

    private static String initializeHall() {
        String hall = "";
        for (int index = 0; index < TOTAL_SEATS; index++) {
            hall += FREE_SEAT;
        }
        return hall;
    }

    private static void printMenu() {
        System.out.println("===== CineDAW =====");
        System.out.println("1. Ver sala");
        System.out.println("2. Comprar entrada");
        System.out.println("3. Estadísticas");
        System.out.println("0. Salir");
        System.out.print("Elige una opción: ");
    }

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

    private static boolean isHallFull(String hall) {
        return hall.indexOf(FREE_SEAT) == -1;
    }

    private static int getSeatPosition(char row, int seatNumber) {
        return (row - FIRST_ROW) * SEATS_PER_ROW + (seatNumber - 1);
    }

    private static boolean isSeatOccupied(String hall, int seatPosition) {
        return hall.charAt(seatPosition) == OCCUPIED_SEAT;
    }

    private static String occupySeat(String hall, int seatPosition) {
        return hall.substring(0, seatPosition) + OCCUPIED_SEAT + hall.substring(seatPosition + 1);
    }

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

    private static String formatEuros(int cents) {
        int euros = cents / 100;
        int remainingCents = cents % 100;
        String formattedCents = (remainingCents < 10 ? "0" : "") + remainingCents;
        return euros + "," + formattedCents + " €";
    }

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
}
