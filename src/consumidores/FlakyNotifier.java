package consumidores;

import java.io.IOException;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

/**
 * Sempre falha -> toda mensagem vai imediatamente para a DLQ.
 *
 * 📖 Diferença importante do nosso EventBus v1: o RabbitMQ NÃO tem
 * retry nativo com backoff. basicNack(requeue=false) mata na hora;
 * requeue=true reentregaria infinitamente (sem contagem!). Em produção,
 * retry no RabbitMQ = fila intermediária com TTL ou retry no app.
 */
public class FlakyNotifier extends ConsumidorBase {

    private int tentativas = 0;

    public FlakyNotifier(Connection conn) throws IOException {
        super(conn, "q.flaky",
              new String[] { "usuario.cadastrado" },
              true);
    }

    @Override
    protected void processar(Delivery delivery) throws Exception {
        tentativas++;
        throw new RuntimeException(
                "Servidor de e-mail indisponível! (tentativa " + tentativas + ")");
    }
}