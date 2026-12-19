package cinema.refactored;

public class CinemaHall {
    public static final int ROWS = 6;
    public static final int SEATS_PER_ROW = 8;
    public static final int TOTAL_SEATS = ROWS * SEATS_PER_ROW;
    public static final char FIRST_ROW = 'A';
    public static final char LAST_ROW = 'F';

    private static final int AISLE_AFTER_SEAT = 4;
    private static final char FREE_SEAT = '-';
    private static final char OCCUPIED_SEAT = 'X';

    private String seats;

    public CinemaHall() {
        this.seats = buildEmptyHall();
    }

    private static String buildEmptyHall() {
        String emptyHall = "";
        for (int index = 0; index < TOTAL_SEATS; index++) {
            emptyHall += FREE_SEAT;
        }
        return emptyHall;
    }

    public boolean isFull() {
        return seats.indexOf(FREE_SEAT) == -1;
    }

    public boolean isSeatOccupied(char row, int seatNumber) {
        return seats.charAt(getSeatPosition(row, seatNumber)) == OCCUPIED_SEAT;
    }

    public void occupySeat(char row, int seatNumber) {
        int seatPosition = getSeatPosition(row, seatNumber);
        // Los String en Java son inmutables: substring() y '+' crean un nuevo String
        // sin modificar el anterior, por lo que debemos reasignar el resultado a seats.
        seats = seats.substring(0, seatPosition) + OCCUPIED_SEAT + seats.substring(seatPosition + 1);
    }

    public int findFirstFreeSeatInRow(char row) {
        int rowStart = (row - FIRST_ROW) * SEATS_PER_ROW;
        int rowEnd = rowStart + SEATS_PER_ROW;
        int firstFreePosition = seats.indexOf(FREE_SEAT, rowStart);

        if (firstFreePosition != -1 && firstFreePosition < rowEnd) {
            return (firstFreePosition - rowStart) + 1;
        }
        return -1;
    }

    public int countOccupiedSeats() {
        int occupiedSeats = 0;
        for (int index = 0; index < seats.length(); index++) {
            if (seats.charAt(index) == FREE_SEAT) {
                continue;
            }
            occupiedSeats++;
        }
        return occupiedSeats;
    }

    public int countFreeSeats() {
        return TOTAL_SEATS - countOccupiedSeats();
    }

    public double calculateOccupancyPercentage() {
        int occupiedSeats = countOccupiedSeats();
        return Math.round(((double) occupiedSeats * 100.0 / TOTAL_SEATS) * 100.0) / 100.0;
    }

    public void display() {
        System.out.println("     P A N T A L L A");
        System.out.println("   1 2 3 4   5 6 7 8");

        for (char row = FIRST_ROW; row <= LAST_ROW; row++) {
            System.out.print(row + "  ");
            for (int seatNumber = 1; seatNumber <= SEATS_PER_ROW; seatNumber++) {
                System.out.print(seats.charAt(getSeatPosition(row, seatNumber)));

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

    private int getSeatPosition(char row, int seatNumber) {
        return (row - FIRST_ROW) * SEATS_PER_ROW + (seatNumber - 1);
    }
}
