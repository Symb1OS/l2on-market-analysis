package ru.namibios.lineage.l2on_market_analysis;

public final class CalendarUtils {

    private CalendarUtils() {

    }

    public static int getHourFromHHMM(String val) {
        var endIndex = val.indexOf(':');
        return Integer.parseInt(val.substring(0, endIndex));
    }

    public static int getMinuteFromHHMM(String val) {
        var endIndex = val.indexOf(':');
        return Integer.parseInt(val.substring(endIndex + 1));
    }

}
