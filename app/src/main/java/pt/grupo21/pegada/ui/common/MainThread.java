package pt.grupo21.pegada.ui.common;

import android.os.Looper;

import androidx.lifecycle.MutableLiveData;

/** Publica num LiveData a partir de qualquer thread. */
public final class MainThread {

    private MainThread() {
    }

    public static <T> void publish(MutableLiveData<T> live, T value) {
        if (Looper.myLooper() == Looper.getMainLooper()) live.setValue(value);
        else live.postValue(value);
    }
}
