package pt.grupo21.pegada.data.trips;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;

/**
 * Viagens de exemplo para a app ter conteúdo enquanto não há base de dados
 * nem deteção real. Cobrem as últimas 4 semanas, com uma rotina parecida
 * com a do pitch: café a pé, metro para o trabalho, às vezes carro para o ginásio.
 */
public final class SampleData {

    static final int DAYS = 28;

    private SampleData() {
    }

    public static List<Trip> trips(long nowMillis) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate();
        List<Trip> list = new ArrayList<>();

        for (int back = DAYS - 1; back >= 0; back--) {
            LocalDate day = today.minusDays(back);
            int dow = day.getDayOfWeek().getValue(); // 1 = segunda
            boolean weekend = dow >= 6;
            int variant = (int) (day.toEpochDay() % 3);

            if (!weekend) {
                add(list, day, 8, 10, "Casa", "Café", TransportMode.A_PE, 0.8, 10, zone);
                TransportMode toWork = variant == 0 ? TransportMode.CARRO : TransportMode.TRANSPORTE_PUBLICO;
                add(list, day, 8, 40, "Café", "Trabalho", toWork, 9.0, toWork == TransportMode.CARRO ? 22 : 30, zone);
                if (dow == 2 || dow == 4) {
                    add(list, day, 18, 20, "Trabalho", "Ginásio", TransportMode.CARRO, 14.0, 25, zone);
                } else {
                    add(list, day, 18, 0, "Trabalho", "Casa", TransportMode.TRANSPORTE_PUBLICO, 9.8, 32, zone);
                }
                if (variant == 1) {
                    add(list, day, 20, 0, "Casa", "Supermercado", TransportMode.CARRO, 1.2, 5, zone);
                }
            } else {
                add(list, day, 11, 0, "Casa", "Parque", TransportMode.OUTRO, 4.5, 20, zone);
                if (dow == 6) {
                    add(list, day, 15, 30, "Casa", "Centro comercial", TransportMode.CARRO, 7.5, 15, zone);
                }
            }
        }

        // Só mostra viagens que já aconteceram.
        list.removeIf(t -> t.getStartMillis() > nowMillis);

        // Garante que o ecrã Hoje tem conteúdo a qualquer hora: se ainda não houve
        // viagens hoje, junta a rotina do pitch nas últimas horas (sem passar a meia-noite).
        long startOfDay = today.atStartOfDay(zone).toInstant().toEpochMilli();
        boolean anyToday = false;
        for (Trip t : list) if (t.getStartMillis() >= startOfDay) anyToday = true;
        if (!anyToday) {
            addAt(list, Math.max(startOfDay, nowMillis - 100 * 60_000L), "Casa", "Café", TransportMode.A_PE, 0.8, 10);
            addAt(list, Math.max(startOfDay + 60_000L, nowMillis - 70 * 60_000L), "Café", "Trabalho",
                    TransportMode.TRANSPORTE_PUBLICO, 9.0, 30);
            addAt(list, Math.max(startOfDay + 120_000L, nowMillis - 30 * 60_000L), "Trabalho", "Ginásio",
                    TransportMode.CARRO, 6.0, 15);
        }
        return list;
    }

    private static void addAt(List<Trip> list, long start, String from, String to,
                              TransportMode mode, double km, int minutes) {
        list.add(new Trip(0, from, to, mode, km, start, minutes));
    }

    private static void add(List<Trip> list, LocalDate day, int hour, int minute, String from, String to,
                            TransportMode mode, double km, int minutes, ZoneId zone) {
        long start = ZonedDateTime.of(day.getYear(), day.getMonthValue(), day.getDayOfMonth(),
                hour, minute, 0, 0, zone).toInstant().toEpochMilli();
        list.add(new Trip(0, from, to, mode, km, start, minutes));
    }
}
