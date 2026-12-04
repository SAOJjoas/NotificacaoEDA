package consumidores;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

import mq.Topologia;

/**
 * Encapsula o "ritual" RabbitMQ de todo consumidor:
 * 1. Declarar sua fila (durável, com DLX opcional);
 * 2. Vinculá-la ao exchange por padrões de roteamento;
 * 3. Escutar com ACK MANUAL — a mensagem só sai da fila
 *    quando o consumidor confirma o processamento.
 */
public abstract class ConsumidorBase {

    protected static final Gson GSON = new Gson();

    private final Channel channel;
    private final String queue;

    protected ConsumidorBase(Connection conn, String queue,
                             String[] routingPatterns, boolean comDlx) throws IOException {
        this.channel = conn.createChannel();
        this.queue = queue;

        Map<String, Object> args = null;
        if (comDlx) {
            // Se alguém fizer basicNack(requeue=false), o BROKER repassa
            // a mensagem para o DLX — a DLQ deixa de ser código nosso!
            args = new HashMap<String, Object>();
            args.put("x-dead-letter-exchange", Topologia.DLX);
            args.put("x-dead-letter-routing-key", Topologia.DLQ_ROUTING_KEY);
        }
        channel.queueDeclare(queue, true, false, false, args);

        // Bindings: cada padrão pode conter curingas:
        //   "*" casa UMA palavra  -> "usuario.*"
        //   "#" casa VÁRIAS       -> "pedido.#"
        for (String pattern : routingPatterns) {
            channel.queueBind(queue, Topologia.EXCHANGE, pattern);
        }

        // autoAck = false: modo manual (garantia de processamento)
        channel.basicConsume(queue, false, (consumerTag, delivery) -> {
            try {
                processar(delivery);
                // Sucesso: confirma. A mensagem é removida da fila.
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            } catch (Exception e) {
                System.err.println("[" + queue + "] Falha: " + e.getMessage());
                try {
                    // requeue=false: sem segunda chance ->
                    // a DLX configurada na fila leva o evento à q.dead
                    channel.basicNack(delivery.getEnvelope().getDeliveryTag(),
                                      false, false);
                } catch (IOException io) {
                    System.err.println("[" + queue + "] Erro no nack: " + io.getMessage());
                }
            }
        }, consumerTag -> { }); // callback de cancelamento (não usamos)
    }

    /** Cada consumidor concreto decide como interpretar a mensagem. */
    protected abstract void processar(Delivery delivery) throws Exception;

    /** Conveniência: corpo da mensagem como String UTF-8. */
    protected String corpo(Delivery d) {
        return new String(d.getBody(), StandardCharsets.UTF_8);
    }
}