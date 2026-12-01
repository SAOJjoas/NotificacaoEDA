package eventos;

import java.time.Instant;
import java.util.UUID;

/**
 * Todo evento do sistema herda daqui.
 * Contém o "envelope": identificação única e momento da ocorrência.
 * Cada evento concreto declara seu próprio tópico.
 */
public abstract class Event {

    private final UUID id = UUID.randomUUID();     // identificador único do evento
    private final Instant occurredAt = Instant.now(); // momento em que ocorreu

    public UUID getId() {
        return id;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    /** Cada evento concreto informa qual tópico representa (ex.: "usuario.cadastrado") */
    public abstract String topic();
}