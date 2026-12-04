package aplicacao;

import com.rabbitmq.client.Connection;

import consumidores.AuditLogger;
import consumidores.DeadLetterMonitor;
import consumidores.EmailNotifier;
import consumidores.FlakyNotifier;
import consumidores.PushNotifier;
import mq.RabbitConnection;
import mq.Topologia;

public class Main {

    public static void main(String[] args) throws Exception {
        // 1. Conecta ao broker na nuvem (CloudAMQP)
        Connection conn = RabbitConnection.create();

        // 2. Garante a topologia (exchanges + DLQ) no broker
        Topologia.configurar(conn.createChannel());

        // 3. Consumidores declaram suas filas/bindings e começam a escutar.
        //    Cada um roda nas threads do cliente Rabbit — não precisamos de pool!
        new EmailNotifier(conn);
        new PushNotifier(conn);
        new AuditLogger(conn);
        new FlakyNotifier(conn);   // tudo que ele pegar vai para a DLQ
        new DeadLetterMonitor(conn);

        // 4. Produtores publicam
        CadastroService cadastro = new CadastroService(conn);
        cadastro.cadastrarUsuario("Ana", "ana@example.com");
        cadastro.realizarPedido("PED-001", "usr-123", "149.90");

        // 5. As entregas são assíncronas: espera para observar
        Thread.sleep(30_000);
        conn.close();
    }
}