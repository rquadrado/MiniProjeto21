package pt.grupo21.pegada.data.local;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Ids únicos sem ter de esperar pela base de dados: começam no instante atual em milissegundos,
 * por isso são sempre maiores do que os de sessões anteriores.
 */
public final class IdGenerator {

    private final AtomicLong last = new AtomicLong(System.currentTimeMillis());

    public long next() {
        return last.incrementAndGet();
    }
}
