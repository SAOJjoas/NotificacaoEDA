package mq;

import java.io.IOException;

import com.rabbitmq.client.Channel;

/**
 * Declara a estrutura que deve existir no broker antes de qualquer fluxo.
 * Declarar é idempotente: se já existe igual, não faz nada — por isso
 * toda aplicação declara sua topologia ao iniciar.
 */
public class Topologia {

    /** Exchange principal, tipo "topic": roteia pelas palavras da routing key. */
    public static final String EXCHANGE = "notificacoes";

    /** Exchange que recebe as mensagens mortas (dead letter exchange). */
    public static final String DLX = "notificacoes.dlx";

    /** Fila que acumula mensagens que falharam, para inspeção. */
    public static final String DLQ = "q.dead";

    /** Routing key que a DLX usa ao repassar mensagens mortas. */
    public static final String DLQ_ROUTING_KEY = "dead";

    public static void configurar(Channel ch) throws IOException {
        // topic exchange: "usuario.cadastrado", "pedido.realizado", etc.
        ch.exchangeDeclare(EXCHANGE, "topic", true); // true = durável

        // A DLQ também é servida por um exchange topic, para flexibilidade
        ch.exchangeDeclare(DLX, "topic", true);
        ch.queueDeclare(DLQ, true, false, false, null);
        ch.queueBind(DLQ, DLX, "#"); // "#" = aceita QUALQUER routing key
    }
}