package pt.grupo21.pegada;

import android.app.Application;

public class PegadaApp extends Application {

    private static AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
    }

    public static AppContainer container() {
        return container;
    }
}
