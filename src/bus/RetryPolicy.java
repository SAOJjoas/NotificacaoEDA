package bus;

/**
 * Política de retentativa com backoff exponencial:
 * 1ª falha -> espera initialBackoffMs
 * 2ª falha -> espera o dobro, e assim por diante.
 */
public class RetryPolicy {

    private final int maxAttempts;       // total de tentativas antes de desistir
    private final long initialBackoffMs; // espera inicial em milissegundos

    public RetryPolicy(int maxAttempts, long initialBackoffMs) {
        this.maxAttempts = maxAttempts;
        this.initialBackoffMs = initialBackoffMs;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    /** Espera antes da N-ésima nova tentativa: 500, 1000, 2000... */
    public long backoffMs(int attempt) {
        return initialBackoffMs * (1L << (attempt - 1)); // 2^(n-1) * inicial
    }
}