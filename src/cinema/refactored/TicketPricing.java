package cinema.refactored;

public class TicketPricing {
    // Precios e importes en céntimos (8,50 € = 850)
    public static final int CHILD_PRICE_CENTS = 500;
    public static final int SENIOR_PRICE_CENTS = 600;
    public static final int GENERAL_PRICE_CENTS = 850;
    public static final int WEEKEND_SURCHARGE_CENTS = 150;
    public static final int WEDNESDAY_DISCOUNT_PERCENT = 30;

    // Límites de edad y días de la semana
    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 120;
    public static final int MIN_DAY = 1;
    public static final int MAX_DAY = 7;

    private static final int CHILD_AGE_LIMIT = 12;
    private static final int SENIOR_MIN_AGE = 65;

    private static final int MONDAY = 1;
    private static final int TUESDAY = 2;
    private static final int WEDNESDAY = 3;
    private static final int THURSDAY = 4;
    private static final int FRIDAY = 5;
    private static final int SATURDAY = 6;
    private static final int SUNDAY = 7;

    public static int calculateBasePrice(int age) {
        if (age < CHILD_AGE_LIMIT) {
            return CHILD_PRICE_CENTS;
        } else if (age >= SENIOR_MIN_AGE) {
            return SENIOR_PRICE_CENTS;
        } else {
            return GENERAL_PRICE_CENTS;
        }
    }

    public static String getFareName(int age) {
        if (age < CHILD_AGE_LIMIT) {
            return "infantil";
        } else if (age >= SENIOR_MIN_AGE) {
            return "senior";
        } else {
            return "general";
        }
    }

    public static int applyDayAdjustment(int basePriceCents, int dayOfWeek) {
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
    }

    public static String getDayAdjustmentMessage(int dayOfWeek) {
        switch (dayOfWeek) {
            case WEDNESDAY:
                return "Miércoles, día del espectador: -" + WEDNESDAY_DISCOUNT_PERCENT + " %";
            case SATURDAY:
            case SUNDAY:
                return "Fin de semana: +" + formatEuros(WEEKEND_SURCHARGE_CENTS);
            default:
                return "";
        }
    }

    public static String formatEuros(int cents) {
        int euros = cents / 100;
        int remainingCents = cents % 100;
        String formattedCents = (remainingCents < 10 ? "0" : "") + remainingCents;
        return euros + "," + formattedCents + " €";
    }
}
