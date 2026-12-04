package consumidores;

import java.io.IOException;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;
import mq.Topologia;

/**
 * Consome a própria DLQ: mostra quem morreu e por quê (motivo está
 * nos headers "x-death" que o broker anexa). Num sistema real,
 * aqui iria alerta, dashboard ou reprocessamento manual.
 */
public class DeadLetterMonitor extends ConsumidorBase {

    public DeadLetterMonitor(Connection conn) throws IOException {
        super(conn, Topologia.DLQ, new String[] { }, false); // sem bindings extras
    }

    @Override
    protected void processar(Delivery delivery) throws Exception {
        System.out.println("[DLQ-MONITOR] Morta | routing: "
                + delivery.getEnvelope().getRoutingKey()
                + " | headers: " + delivery.getProperties().getHeaders()
                + " | corpo: " + corpo(delivery));
    }
}