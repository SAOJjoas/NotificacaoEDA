package mq;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

/**
 * Fábrica de conexões com o broker.
 * Uma única conexão é compartilhada; canais são abertos por ator
 * (cada produtor/consumidor abre o seu — canais NÃO são thread-safe).
 */
public class RabbitConnection {

    // Cole aqui a AMQP URL do CloudAMQP. (Alternativa: definir a
    // variável de ambiente AMQP_URL e o código a usa automaticamente.)
    private static final String URL = System.getenv("AMQP_URL") != null
            ? System.getenv("AMQP_URL")
            : "amqps://rcsgselu:wVOMuNBvgxb6s0dW6t5SLYEdkWnNSq1B@jackal.rmq.cloudamqp.com/rcsgselu";

    public static Connection create() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setUri(URL); // amqps = AMQP + TLS (conexão criptografada, porta 5671)
        factory.setConnectionTimeout(10_000);
        return factory.newConnection("sistema-notificacoes");
    }
}