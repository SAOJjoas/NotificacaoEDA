package aplicacao;

import java.util.Date;
import java.util.UUID;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

import eventos.PedidoRealizado;
import eventos.UsuarioCadastrado;
import mq.Topologia;

/**
 * Produtor. Continua sem conhecer nenhum consumidor — agora nem
 * conhece filas: publica no EXCHANGE e o broker roteia.
 */
public class CadastroService {

    private final Channel channel;

    public CadastroService(Connection conn) throws java.io.IOException {
        this.channel = conn.createChannel();
    }

    /** Monta o "envelope" AMQP: persistente, com id e timestamp. */
    private AMQP.BasicProperties envelope() {
        return new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .deliveryMode(2)                         // persistente: sobrevive a restart do broker
                .messageId(UUID.randomUUID().toString()) // nosso antigo Event.id!
                .timestamp(new Date())                   // nosso antigo occurredAt!
                .build();
    }

    public void cadastrarUsuario(String nome, String email) throws java.io.IOException {
        UsuarioCadastrado evento = new UsuarioCadastrado(
                UUID.randomUUID().toString(), email, nome);

        channel.basicPublish(Topologia.EXCHANGE, UsuarioCadastrado.TOPIC,
                envelope(), evento.toJson().getBytes("UTF-8"));

        System.out.println("[PRODUTOR] Publicado: " + UsuarioCadastrado.TOPIC);
    }

    public void realizarPedido(String pedidoId, String usuarioId, String valor)
            throws java.io.IOException {
        PedidoRealizado evento = new PedidoRealizado(pedidoId, usuarioId, valor);

        channel.basicPublish(Topologia.EXCHANGE, PedidoRealizado.TOPIC,
                envelope(), evento.toJson().getBytes("UTF-8"));

        System.out.println("[PRODUTOR] Publicado: " + PedidoRealizado.TOPIC);
    }
}