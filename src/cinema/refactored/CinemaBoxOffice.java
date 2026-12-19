package cinema.refactored;

import java.util.Locale;
import java.util.Scanner;

public class CinemaBoxOffice {
    private static final int OPTION_EXIT = 0;
    private static final int OPTION_VIEW_HALL = 1;
    private static final int OPTION_BUY_TICKET = 2;
    private static final int OPTION_STATISTICS = 3;

    private final ConsoleInput input;
    private final CinemaHall hall;
    private int ticketsSold;
    private int totalRevenueCents;

    public CinemaBoxOffice(ConsoleInput input, CinemaHall hall) {
        this.input = input;
        this.hall = hall;
        this.ticketsSold = 0;
        this.totalRevenueCents = 0;
    }

    public static void main(String[] args) {
        ConsoleInput input = new ConsoleInput(new Scanner(System.in));
        CinemaHall hall = new CinemaHall();
        CinemaBoxOffice boxOffice = new CinemaBoxOffice(input, hall);
        boxOffice.run();
    }

    public void run() {
        int option;

        do {
            printMenu();
            option = input.readMenuOption();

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
            System.out.println();
        } while (option != OPTION_EXIT);

        input.close();
    }

    private void printMenu() {
        System.out.println("===== CineDAW =====");
        System.out.println("1. Ver sala");
        System.out.println("2. Comprar entrada");
        System.out.println("3. Estadísticas");
        System.out.println("0. Salir");
        System.out.print("Elige una opción: ");
    }

    private void buyTicket() {
        if (hall.isFull()) {
            System.out.println("La sala está completa. No quedan butacas libres.");
            return;
        }

        char row = input.readRow(CinemaHall.FIRST_ROW, CinemaHall.LAST_ROW);
        int seatNumber = input.readIntInRange(
                "Butaca (1-" + CinemaHall.SEATS_PER_ROW + "): ",
                1,
                CinemaHall.SEATS_PER_ROW,
                "Butaca no válida. Debe ser un número entre 1 y " + CinemaHall.SEATS_PER_ROW + "."
        );

        if (hall.isSeatOccupied(row, seatNumber)) {
            System.out.println("La butaca " + row + seatNumber + " ya está ocupada.");
            displayRowSuggestion(row);
            return;
        }

        int age = input.readIntInRange(
                "Edad del espectador: ",
                TicketPricing.MIN_AGE,
                TicketPricing.MAX_AGE,
                "Edad no válida. Debe estar entre " + TicketPricing.MIN_AGE + " y " + TicketPricing.MAX_AGE + "."
        );

        int dayOfWeek = input.readIntInRange(
                "Día de la semana (1=lunes ... 7=domingo): ",
                TicketPricing.MIN_DAY,
                TicketPricing.MAX_DAY,
                "Día no válido. Debe ser un número entre " + TicketPricing.MIN_DAY + " y " + TicketPricing.MAX_DAY + "."
        );

        int basePriceCents = TicketPricing.calculateBasePrice(age);
        int finalPriceCents = TicketPricing.applyDayAdjustment(basePriceCents, dayOfWeek);

        System.out.println("Tarifa: " + TicketPricing.getFareName(age));
        String dayMessage = TicketPricing.getDayAdjustmentMessage(dayOfWeek);
        if (!dayMessage.isEmpty()) {
            System.out.println(dayMessage);
        }
        System.out.println("Total a pagar: " + TicketPricing.formatEuros(finalPriceCents));

        hall.occupySeat(row, seatNumber);
        ticketsSold++;
        totalRevenueCents += finalPriceCents;
        System.out.println("Entrada vendida: fila " + row + ", butaca " + seatNumber + ".");
    }

    private void displayRowSuggestion(char row) {
        int suggestedSeat = hall.findFirstFreeSeatInRow(row);
        if (suggestedSeat != -1) {
            System.out.println("Sugerencia: la primera butaca libre en la fila " + row + " es la " + row + suggestedSeat + ".");
        } else {
            System.out.println("No quedan butacas libres en la fila " + row + ".");
        }
    }

    private void displayStatistics() {
        System.out.println("Entradas vendidas: " + formatTicketCount(ticketsSold));
        System.out.println("Recaudación: " + TicketPricing.formatEuros(totalRevenueCents));

        int occupiedSeats = hall.countOccupiedSeats();
        int freeSeats = hall.countFreeSeats();
        System.out.println("Butacas ocupadas: " + occupiedSeats + " | libres: " + freeSeats);

        double occupancyPercentage = hall.calculateOccupancyPercentage();
        System.out.println("Ocupación: " + String.format(Locale.US, "%.2f", occupancyPercentage) + " %");
    }

    private String formatTicketCount(int count) {
        String ticketWord = (count == 1) ? "entrada" : "entradas";
        return count + " " + ticketWord;
    }
}
