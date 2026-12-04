package consumidores;

import java.io.IOException;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;
import eventos.UsuarioCadastrado;

public class EmailNotifier extends ConsumidorBase {

    public EmailNotifier(Connection conn) throws IOException {
        super(conn, "q.email",
              new String[] { UsuarioCadastrado.TOPIC }, // binding exato
              true);                                    // com DLX
    }

    @Override
    protected void processar(Delivery delivery) throws Exception {
        // Deserializa o JSON de volta para objeto tipado
        UsuarioCadastrado e = GSON.fromJson(corpo(delivery), UsuarioCadastrado.class);
        System.out.println("[EMAIL] Boas-vindas para " + e.getEmail()
                + " (usuário " + e.getNome() + ")");
    }
}