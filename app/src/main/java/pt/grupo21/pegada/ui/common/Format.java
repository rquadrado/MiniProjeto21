package pt.grupo21.pegada.ui.common;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatação de valores para o ecrã, em português de Portugal. Java puro, para poder ser testado. */
public final class Format {

    public static final Locale PT = Locale.forLanguageTag("pt-PT");

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm", PT);
    private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("d MMM", PT);
    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("d MMM yyyy", PT);
    private static final DateTimeFormatter WEEKDAY = DateTimeFormatter.ofPattern("EEEE, d MMM", PT);

    private Format() {
    }

    /** 0 → "0 g", 0,045 → "45 g", 2,8 → "2,8 kg", 182,4 → "182 kg". */
    public static String kg(double kg) {
        if (kg <= 0.0005) return "0 g";
        if (kg < 0.1) return Math.round(kg * 1000) + " g";
        NumberFormat nf = NumberFormat.getNumberInstance(PT);
        nf.setMaximumFractionDigits(kg >= 100 ? 0 : 1);
        nf.setMinimumFractionDigits(0);
        return nf.format(kg) + " kg";
    }

    /** Só o número, para o valor grande dos cartões ("3,4"). */
    public static String kgNumber(double kg) {
        if (kg <= 0.0005) return "0";
        NumberFormat nf = NumberFormat.getNumberInstance(PT);
        nf.setMaximumFractionDigits(kg >= 100 ? 0 : 1);
        nf.setMinimumFractionDigits(kg >= 100 ? 0 : 1);
        return nf.format(kg);
    }

    /** 0.8 → "80%" */
    public static String percent(double fraction) {
        return Math.round(fraction * 100) + "%";
    }

    /** 1.02 → "−1 kg"; o sinal de menos tipográfico, para poupanças. */
    public static String saving(double kg) {
        return "−" + kg(kg);
    }

    public static String km(double km) {
        NumberFormat nf = NumberFormat.getNumberInstance(PT);
        nf.setMaximumFractionDigits(km < 10 ? 1 : 0);
        return nf.format(km) + " km";
    }

    public static String minutes(int min) {
        if (min < 60) return min + " min";
        return (min / 60) + " h " + (min % 60) + " min";
    }

    public static String hour(long millis, ZoneId zone) {
        return HOUR.format(Instant.ofEpochMilli(millis).atZone(zone));
    }

    public static String dayMonth(long millis, ZoneId zone) {
        return DAY_MONTH.format(Instant.ofEpochMilli(millis).atZone(zone));
    }

    public static String fullDate(long millis, ZoneId zone) {
        return FULL_DATE.format(Instant.ofEpochMilli(millis).atZone(zone));
    }

    /** "Quinta-feira, 26 nov" */
    public static String weekday(long millis, ZoneId zone) {
        String s = WEEKDAY.format(Instant.ofEpochMilli(millis).atZone(zone));
        return s.substring(0, 1).toUpperCase(PT) + s.substring(1);
    }

    /** (-12.3, "à semana anterior") → "▼ 12% face à semana anterior" */
    public static String change(Double percent, String comparedTo) {
        if (percent == null) return "Ainda sem dados para comparar";
        long rounded = Math.round(Math.abs(percent));
        String arrow = percent < 0 ? "▼ " : percent > 0 ? "▲ " : "";
        return arrow + rounded + "% face " + comparedTo;
    }
}
