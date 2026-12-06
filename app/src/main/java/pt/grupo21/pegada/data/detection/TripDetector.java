package pt.grupo21.pegada.data.detection;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import pt.grupo21.pegada.data.challenges.ChallengeRepository;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.domain.TripClassifier;

/**
 * Deteção automática de deslocações — SIMULADA.
 * A cada {@link #INTERVAL_MS} gera os dados brutos de um trajeto (distância, duração,
 * paragens, passos) e o {@link TripClassifier} decide o modo. Quando há desafios por
 * cumprir, às vezes simula a viagem feita com a alternativa, para se ver o ciclo completo.
 * Na versão final os dados vêm da localização e da Activity Recognition API.
 */
public class TripDetector {

    public interface Listener {
        void onRunningChanged(boolean running);
    }

    public interface DetectionListener {
        void onTripDetected(Trip trip);
    }

    public static final long INTERVAL_MS = 8_000;
    private static final String TAG = "TripDetector";
    /** Probabilidade (em %) de a próxima viagem ser a de um desafio por cumprir. */
    private static final int CHALLENGE_CHANCE = 45;

    /** Trajetos possíveis: origem, destino, km, minutos, paragens, passos detetados. */
    private static final Object[][] TEMPLATES = {
            {"Casa", "Café", 0.8, 10, 0, true},
            {"Café", "Trabalho", 9.0, 22, 1, false},
            {"Café", "Trabalho", 9.0, 30, 6, false},
            {"Trabalho", "Ginásio", 6.0, 15, 1, false},
            {"Casa", "Parque", 4.5, 20, 0, false},
            {"Trabalho", "Casa", 9.8, 32, 5, false},
            {"Casa", "Supermercado", 1.2, 3, 1, false},
    };

    private final TripRepository trips;
    private final ChallengeRepository challenges;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final List<DetectionListener> detectionListeners = new CopyOnWriteArrayList<>();
    private boolean running;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            detectOne();
            handler.postDelayed(this, INTERVAL_MS);
        }
    };

    public TripDetector(TripRepository trips, ChallengeRepository challenges) {
        this.trips = trips;
        this.challenges = challenges;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean on) {
        if (on == running) return;
        running = on;
        handler.removeCallbacks(tick);
        if (on) handler.postDelayed(tick, INTERVAL_MS / 2);
        for (Listener l : listeners) l.onRunningChanged(on);
    }

    public void addListener(Listener l) {
        listeners.add(l);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    public void addDetectionListener(DetectionListener l) {
        detectionListeners.add(l);
    }

    private void detectOne() {
        String origin;
        String destination;
        double km;
        int minutes;
        int stops;
        boolean steps;

        Challenge open = pickOpenChallenge();
        if (open != null) {
            origin = open.getOrigin();
            destination = open.getDestination();
            km = open.getDistanceKm();
            minutes = Math.max(1, open.getAltDurationMin());
            stops = open.getAltMode() == TransportMode.TRANSPORTE_PUBLICO ? 5 : 0;
            steps = open.getAltMode() == TransportMode.A_PE;
        } else {
            Object[] t = TEMPLATES[random.nextInt(TEMPLATES.length)];
            origin = (String) t[0];
            destination = (String) t[1];
            km = (double) t[2];
            minutes = (int) t[3];
            stops = (int) t[4];
            steps = (boolean) t[5];
        }

        TransportMode mode = TripClassifier.classify(km, minutes, stops, steps);
        long start = System.currentTimeMillis() - minutes * 60_000L;
        Trip saved = trips.add(new Trip(0, origin, destination, mode, km, start, minutes));
        Log.d(TAG, "Detetada: " + saved.getRoute() + " -> " + mode);
        for (DetectionListener l : detectionListeners) l.onTripDetected(saved);
    }

    private Challenge pickOpenChallenge() {
        if (random.nextInt(100) >= CHALLENGE_CHANCE) return null;
        List<Trip> all = trips.getAll();
        List<Challenge> open = new ArrayList<>();
        for (Challenge c : challenges.getAll()) if (!c.isDone(all)) open.add(c);
        return open.isEmpty() ? null : open.get(random.nextInt(open.size()));
    }
}
