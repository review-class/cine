package cinema.refactored;

import java.util.InputMismatchException;
import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readMenuOption() {
        try {
            int option = scanner.nextInt();
            scanner.nextLine(); // Limpia el salto de línea pendiente tras nextInt().
            return option;
        } catch (InputMismatchException exception) {
            scanner.nextLine(); // Descarta el texto inválido introducido.
            return -1;
        }
    }

    public char readRow(char firstRow, char lastRow) {
        char row = ' ';
        boolean isValid = false;

        while (!isValid) {
            System.out.print("Fila (" + firstRow + "-" + lastRow + "): ");
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.length() == 1 && input.charAt(0) >= firstRow && input.charAt(0) <= lastRow) {
                row = input.charAt(0);
                isValid = true;
            } else {
                System.out.println("Fila no válida. Debe ser una letra entre " + firstRow + " y " + lastRow + ".");
            }
        }
        return row;
    }

    // Refactor (DRY): un único método sustituye a readSeatNumber, readAge y readDayOfWeek,
    // que antes repetían exactamente el mismo bucle do-while + try-catch.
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

    public void close() {
        scanner.close();
    }
}
