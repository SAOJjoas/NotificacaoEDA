package bus;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import eventos.Event;

/**
 * O "broker" em memória. Responsabilidades:
 * 1. Guardar quem está inscrito em cada tipo de evento;
 * 2. Receber publicações e entregá-las a todos os inscritos;
 * 3. Entregar de forma ASSÍNCRONA (thread separada, como um broker real);
 * 4. Aplicar retry com backoff e, esgotadas as tentativas, enviar à DLQ.
 *
 * O produtor não sabe quem consome; o consumidor não sabe quem produz.
 */
public class EventBus {

    /**
     * Registro de uma inscrição: guarda o TIPO de evento que o consumidor
     * entende. Assim o handler recebe o evento já tipado, sem casts.
     */
    private static class Subscription {
        final Class<? extends Event> eventType;
        final Consumer<Event> handler;

        Subscription(Class<? extends Event> eventType, Consumer<Event> handler) {
            this.eventType = eventType;
            this.handler = handler;
        }
    }

    /** Tópico -> lista de inscrições. Estruturas concorrentes: o pool acessa em paralelo. */
    private final Map<String, List<Subscription>> subscribers =
            new ConcurrentHashMap<String, List<Subscription>>();

    /** Pool de threads Java 8: cada entrega roda em paralelo, como no Kafka. */
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    private final RetryPolicy retryPolicy = new RetryPolicy(3, 500);
    private final DeadLetterQueue dlq = new DeadLetterQueue();

    public DeadLetterQueue getDlq() {
        return dlq;
    }

        /**
     * Inscrição TIPADA: bus.subscribe(UsuarioCadastrado.class, evento -> ...).
     * O tópico é lido da constante estática TOPIC do evento —
     * sem instanciação e sem Strings digitadas à mão.
     */
    public <T extends Event> void subscribe(Class<T> eventType, Consumer<T> handler) {
        String topic;
        try {
            // Lê o campo estático público TOPIC da classe do evento
            topic = (String) eventType.getField("TOPIC").get(null);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "O evento " + eventType.getName()
                    + " precisa declarar public static final String TOPIC", e);
        }

        Subscription sub = new Subscription(eventType, wrap(handler));

        List<Subscription> list = subscribers.get(topic);
        if (list == null) {
            list = new CopyOnWriteArrayList<Subscription>();
            subscribers.putIfAbsent(topic, list);
            list = subscribers.get(topic);
        }
        list.add(sub);
    }

    /** Adapta Consumer<T> para Consumer<Event> num único lugar (cast seguro interno). */
    private <T extends Event> Consumer<Event> wrap(final Consumer<T> handler) {
        return new Consumer<Event>() {
            @SuppressWarnings("unchecked")
            @Override
            public void accept(Event event) {
                handler.accept((T) event);
            }
        };
    }

    /**
     * Publicação: dispara TODOS os inscritos do tópico, cada um em sua thread,
     * sem esperar o resultado. O publicador volta imediatamente ao trabalho.
     */
    public void publish(final Event event) {
        List<Subscription> subs = subscribers.get(event.topic());
        if (subs == null || subs.isEmpty()) {
            System.out.println("[BUS] Nenhum consumidor para o tópico " + event.topic());
            return;
        }

        for (final Subscription sub : subs) {
            CompletableFuture.runAsync(new Runnable() {
                @Override
                public void run() {
                    dispatchWithRetry(event, sub);
                }
            }, executor);
        }
    }

    /**
     * Loop de resiliência: tenta processar; se falhar, espera o backoff
     * e tenta de novo; esgotadas as tentativas, envia à DLQ.
     */
    private void dispatchWithRetry(final Event event, final Subscription sub) {
        int attempt = 0;
        while (true) {
            attempt++;
            try {
                sub.handler.accept(event);
                return; // sucesso: sai do loop
            } catch (Exception e) {
                if (attempt >= retryPolicy.getMaxAttempts()) {
                    dlq.send(event, "Falhou após " + attempt
                            + " tentativas: " + e.getMessage());
                    return;
                }
                long wait = retryPolicy.backoffMs(attempt);
                System.err.println("[BUS] Tentativa " + attempt + " falhou ("
                        + e.getMessage() + "). Tentando novamente em " + wait + "ms");
                try {
                    Thread.sleep(wait);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    dlq.send(event, "Interrompido durante retry");
                    return;
                }
            }
        }
    }

    /** Encerra o pool de threads ao fim da aplicação. */
    public void shutdown() {
        executor.shutdown();
    }
}