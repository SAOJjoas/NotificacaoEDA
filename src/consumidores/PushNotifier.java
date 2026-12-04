package consumidores;

import java.io.IOException;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;
import eventos.PedidoRealizado;

public class PushNotifier extends ConsumidorBase {

    public PushNotifier(Connection conn) throws IOException {
        super(conn, "q.push",
              new String[] { PedidoRealizado.TOPIC },
              true);
    }

    @Override
    protected void processar(Delivery delivery) throws Exception {
        PedidoRealizado e = GSON.fromJson(corpo(delivery), PedidoRealizado.class);
        System.out.println("[PUSH] Pedido " + e.getPedidoId()
                + " confirmado! Valor: R$ " + e.getValorTotal()
                + " | Usuário: " + e.getUsuarioId());
    }
}