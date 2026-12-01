package consumidores;

import bus.EventBus;
import eventos.UsuarioCadastrado;

/**
 * Consumidor de boas-vindas. Escuta apenas UsuarioCadastrado.
 * Recebe o evento JÁ TIPADO — nenhum cast necessário.
 */
public class EmailNotifier {

    public EmailNotifier(EventBus bus) {
        bus.subscribe(UsuarioCadastrado.class, event ->
            System.out.println("[EMAIL] Boas-vindas para " + event.getEmail()
                    + " (usuário " + event.getNome() + ")"));
        // Aqui iria a chamada real ao provedor de e-mail (SMTP, SES etc.)
    }
}