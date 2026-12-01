package consumidores;

import bus.EventBus;
import eventos.Event;
import eventos.PedidoRealizado;
import eventos.UsuarioCadastrado;

/**
 * Consumidor "abanico": escuta VÁRIOS tópicos para registrar auditoria.
 * Os produtores não precisam saber que ele existe — ele apareceu/de saparece
 * sem mudar uma linha em nenhum outro código.
 */
public class AuditLogger {

    public AuditLogger(EventBus bus) {
        bus.subscribe(UsuarioCadastrado.class, e -> log(e, "Usuário cadastrado"));
        bus.subscribe(PedidoRealizado.class,   e -> log(e, "Pedido realizado"));
    }

    private void log(Event e, String descricao) {
        System.out.println("[AUDIT] " + e.getOccurredAt() + " | "
                + e.getId() + " | " + descricao);
    }
}