package bus;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import eventos.Event;

/**
 * Fila onde mensagens vão quando falham em TODAS as tentativas.
 * Nenhuma mensagem simplesmente desaparece: ou é processada, ou acaba aqui.
 */
public class DeadLetterQueue {

    /** Representa uma mensagem que morreu, com o motivo e o horário. */
    public static class DeadMessage {
        public final Event event;
        public final String reason;
        public final String diedAt;

        DeadMessage(Event event, String reason) {
            this.event = event;
            this.reason = reason;
            this.diedAt = new SimpleDateFormat("HH:mm:ss").format(new Date());
        }
    }

    // BlockingQueue é thread-safe: várias threads do pool podem enfileirar ao mesmo tempo.
    // Num sistema real, isso seria um tópico dedicado num broker (ex.: "usuario.cadastrado.DLT").
    private final BlockingQueue<DeadMessage> deadMessages =
            new LinkedBlockingQueue<DeadMessage>();

    public void send(Event event, String reason) {
        deadMessages.add(new DeadMessage(event, reason));
        System.err.println("[DLQ] Evento " + event.getId()
                + " do tópico " + event.topic() + " movido para a DLQ. Motivo: " + reason);
    }

    /** Quantidade de mensagens mortas aguardando inspeção/reprocessamento. */
    public int size() {
        return deadMessages.size();
    }
}