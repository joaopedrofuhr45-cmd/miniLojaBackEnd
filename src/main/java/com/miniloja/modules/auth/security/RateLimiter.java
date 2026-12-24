package com.miniloja.modules.auth.security;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Janela fixa em memória: no máximo {@code max} tentativas por chave a cada {@code window}.
 * Serve para UMA instância da API; com várias, o contador teria que ir para um Redis.
 */
public class RateLimiter {

    private record Window(long start, int count) {
    }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int max;
    private final long windowMillis;
    private final Clock clock;
    private volatile long lastCleanup;

    public RateLimiter(int max, Duration window, Clock clock) {
        this.max = max;
        this.windowMillis = window.toMillis();
        this.clock = clock;
    }

    public boolean tryAcquire(String key) {
        long now = clock.millis();
        cleanup(now);
        Window current = windows.compute(key, (k, w) -> w == null || now - w.start() >= windowMillis
                ? new Window(now, 1)
                : new Window(w.start(), Math.min(w.count() + 1, max + 1)));
        return current.count() <= max;
    }

    /** Zera a contagem da chave (ex.: login que deu certo). */
    public void reset(String key) {
        windows.remove(key);
    }

    /** Remove janelas vencidas para o mapa não crescer para sempre. */
    private void cleanup(long now) {
        if (now - lastCleanup < windowMillis) {
            return;
        }
        lastCleanup = now;
        windows.values().removeIf(w -> now - w.start() >= windowMillis);
    }
}
