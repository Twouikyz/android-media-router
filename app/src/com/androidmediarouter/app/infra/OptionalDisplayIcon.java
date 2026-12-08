package com.androidmediarouter.app.infra;

import java.util.concurrent.Callable;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/** Adds optional artwork without making it a prerequisite for metadata publication. */
final class OptionalDisplayIcon<I> {
    private final Callable<I> load;
    private final Consumer<String> log;
    private boolean attempted;
    private I icon;

    OptionalDisplayIcon(Callable<I> load, Consumer<String> log) {
        this.load = load;
        this.log = log;
    }

    <M> void publish(M base, BiFunction<M, I, M> decorate, Consumer<M> deliver) {
        if (!attempted) {
            attempted = true;
            try {
                icon = load.call();
            } catch (Exception | OutOfMemoryError error) {
                icon = null;
            }
            if (icon == null) log.accept("Icône de session indisponible");
        }
        if (icon != null) {
            try {
                deliver.accept(decorate.apply(base, icon));
                return;
            } catch (RuntimeException | OutOfMemoryError error) {
                icon = null;
                log.accept("Publication de l’icône de session indisponible");
            }
        }
        deliver.accept(base);
    }
}
