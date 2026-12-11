package fr.hubcore.util;

/** Formatage de durees en francais. */
public final class TimeUtil {

    private TimeUtil() {}

    /** Ex: 120 -> "5 jours", 27 -> "1 jour 3 h", 5 -> "5 h". */
    public static String formatHours(long hours) {
        long days = hours / 24;
        long rest = hours % 24;
        if (days > 0 && rest > 0) return days + (days > 1 ? " jours " : " jour ") + rest + " h";
        if (days > 0) return days + (days > 1 ? " jours" : " jour");
        return rest + " h";
    }

    /** Ex: "4 j 3 h" ou "12 min". */
    public static String formatMillis(long millis) {
        long minutes = (long) Math.ceil(millis / 60000.0);
        if (minutes <= 0) return "moins d'une minute";
        long days = minutes / 1440;
        long hours = (minutes % 1440) / 60;
        long mins = minutes % 60;
        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append(" j ");
        if (hours > 0) sb.append(hours).append(" h ");
        if (mins > 0 && days == 0) sb.append(mins).append(" min");
        return sb.toString().trim();
    }
}
