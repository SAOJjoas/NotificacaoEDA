package aplicacao;

import java.math.BigDecimal;

import bus.EventBus;
import consumidores.AuditLogger;
import consumidores.EmailNotifier;
import consumidores.FlakyNotifier;
import consumidores.PushNotifier;
import eventos.PedidoRealizado;

/**
 * Monta a aplicação ("composition root"): cria o barramento, registra os
 * consumidores e dispara as ações de negócio.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        // 1. O barramento (nosso "broker")
        EventBus bus = new EventBus();

        // 2. Consumidores se inscrevem nos eventos que lhes interessam
        new EmailNotifier(bus);
        new PushNotifier(bus);
        new AuditLogger(bus);
        new FlakyNotifier(bus); // falha 2x de propósito: observe o retry!

        // 3. Produtores publicam eventos, sem saber quem escuta
        CadastroService cadastro = new CadastroService(bus);
        cadastro.cadastrarUsuario("Ana", "ana@example.com");

        // Outro fluxo, outro tópico — o mesmo barramento
        bus.publish(new PedidoRealizado("PED-001", "usr-123",
                new BigDecimal("149.90")));

        // 4. Dá tempo dos consumidores assíncronos terminarem e encerra
        Thread.sleep(6000);
        bus.shutdown();

        System.out.println("Mensagens na DLQ: " + bus.getDlq().size());
    }
}