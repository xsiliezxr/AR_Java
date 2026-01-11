package com.angelsiliezar.arjava.util;

import javafx.application.Platform;

/**
 * Utilidades para asegurar la ejecución en el hilo de JavaFX.
 */
public final class FXUtils {

    private FXUtils() { }

    /**
     * Ejecuta siempre en el hilo de JavaFX usando Platform.runLater.
     */
    public static void runOnFx(Runnable runnable) {
        Platform.runLater(runnable);
    }

    /**
     * Si ya está en el hilo de JavaFX, ejecuta inmediatamente; de lo contrario, usa Platform.runLater.
     */
    public static void runOnFxIfNeeded(Runnable runnable) {
        if (Platform.isFxApplicationThread()) {
            runnable.run();
        } else {
            Platform.runLater(runnable);
        }
    }
}

