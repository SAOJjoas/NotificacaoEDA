package consumidores;

import java.io.IOException;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

/**
 * Auditoria usando CURINGAS de roteamento — sem deserializar nada!
 * "usuario.*" + "pedido.#" pegam tudo. O envelope AMQP
 * (routing key, messageId) já basta para auditar.
 */
public class AuditLogger extends ConsumidorBase {

    public AuditLogger(Connection conn) throws IOException {
        super(conn, "q.audit",
              new String[] { "usuario.*", "pedido.#" },
              false); // sem DLX: auditoria que falha, paciência
    }

    @Override
    protected void processar(Delivery delivery) throws Exception {
        System.out.println("[AUDIT] " + delivery.getEnvelope().getRoutingKey()
                + " | msg " + delivery.getProperties().getMessageId()
                + " | " + corpo(delivery));
    }
}