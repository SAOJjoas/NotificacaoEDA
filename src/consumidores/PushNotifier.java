package consumidores;

import bus.EventBus;
import eventos.PedidoRealizado;

/**
 * Consumidor de push. Escuta apenas PedidoRealizado.
 * Demonstra que consumidores diferentes vivem em fluxos diferentes.
 */
public class PushNotifier {

    public PushNotifier(EventBus bus) {
        bus.subscribe(PedidoRealizado.class, event ->
            System.out.println("[PUSH] Pedido " + event.getPedidoId()
                    + " confirmado! Valor: R$ " + event.getValorTotal()
                    + " | Usuário: " + event.getUsuarioId()));
    }
}