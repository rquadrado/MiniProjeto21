package pt.grupo21.pegada.ui.notifications;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.data.challenges.ChallengeRepository;
import pt.grupo21.pegada.data.detection.TripDetector;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Alternative;
import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.SuggestionEngine;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.SeverityStyle;
import pt.grupo21.pegada.ui.main.MainActivity;
import pt.grupo21.pegada.ui.trip.TripDetailActivity;

/**
 * Notificações: avisa quando é detetada uma viagem de carro com alternativa mais limpa
 * e quando uma viagem cumpre um desafio aceite.
 */
public class TripNotifier implements TripDetector.DetectionListener {

    public static final String CHANNEL_TRIPS = "viagens";
    public static final String CHANNEL_CHALLENGES = "desafios";
    /** Intervalo mínimo entre avisos de viagens, para não incomodar. */
    private static final long MIN_GAP_MS = 25_000;
    private static final int ID_CHALLENGE_BASE = 10_000;

    private final Context context;
    private final TripRepository trips;
    private final ChallengeRepository challenges;
    private long lastTripNotification;

    public TripNotifier(Context context, TripRepository trips, ChallengeRepository challenges) {
        this.context = context.getApplicationContext();
        this.trips = trips;
        this.challenges = challenges;
    }

    public static void createChannels(Context context) {
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm == null) return;
        NotificationChannel tripsChannel = new NotificationChannel(CHANNEL_TRIPS,
                context.getString(R.string.channel_trips), NotificationManager.IMPORTANCE_DEFAULT);
        tripsChannel.setDescription(context.getString(R.string.channel_trips_description));
        NotificationChannel challengesChannel = new NotificationChannel(CHANNEL_CHALLENGES,
                context.getString(R.string.channel_challenges), NotificationManager.IMPORTANCE_HIGH);
        challengesChannel.setDescription(context.getString(R.string.channel_challenges_description));
        nm.createNotificationChannel(tripsChannel);
        nm.createNotificationChannel(challengesChannel);
    }

    @Override
    public void onTripDetected(Trip trip) {
        // 1) A viagem cumpriu um desafio pela primeira vez?
        for (Challenge c : challenges.getAll()) {
            if (c.isCompletedBy(trip) && !doneBefore(c, trip)) {
                notifyChallengeDone(c, trip);
                return;
            }
        }
        // 2) Viagem de carro com uma alternativa mais limpa.
        if (trip.getMode() != TransportMode.CARRO) return;
        Alternative alt = SuggestionEngine.bestRealisticAlternative(trip);
        if (alt == null) return;
        long now = System.currentTimeMillis();
        if (now - lastTripNotification < MIN_GAP_MS) return;
        lastTripNotification = now;
        notifyTrip(trip, alt);
    }

    private boolean doneBefore(Challenge c, Trip current) {
        for (Trip t : trips.getAll()) {
            if (t.getId() != current.getId() && c.isCompletedBy(t)) return true;
        }
        return false;
    }

    private void notifyTrip(Trip trip, Alternative alt) {
        String title = context.getString(R.string.notif_trip_title, trip.getRoute());
        String text = context.getString(R.string.notif_trip_text, trip.getMode().getLabel(),
                Format.kg(trip.getEmissionsKg()), alt.getDescription().toLowerCase(Format.PT),
                Format.kg(trip.getEmissionsKg() - alt.getEmissionsKg()));

        Intent open = TripDetailActivity.intent(context, trip.getId());
        PendingIntent pi = TaskStackBuilder.create(context)
                .addNextIntentWithParentStack(open)
                .getPendingIntent((int) trip.getId(), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        post((int) trip.getId(), new NotificationCompat.Builder(context, CHANNEL_TRIPS)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(SeverityStyle.color(context, trip.getSeverity()))
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build());
    }

    private void notifyChallengeDone(Challenge c, Trip trip) {
        String title = context.getString(R.string.notif_challenge_title);
        String text = context.getString(R.string.notif_challenge_text, c.getRoute(),
                c.getAltDescription().toLowerCase(Format.PT), Format.kg(c.getSavingKg()));

        Intent open = new Intent(context, MainActivity.class)
                .putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_LEAGUE)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, (int) c.getId(), open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        post(ID_CHALLENGE_BASE + (int) c.getId(), new NotificationCompat.Builder(context, CHANNEL_CHALLENGES)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.sev_limpo))
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build());
    }

    @SuppressLint("MissingPermission")
    private void post(int id, android.app.Notification notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return; // o utilizador não deu permissão: a app funciona na mesma, só sem avisos
        }
        NotificationManagerCompat.from(context).notify(id, notification);
    }
}
