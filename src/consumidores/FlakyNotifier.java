package consumidores;

import bus.EventBus;
import eventos.UsuarioCadastrado;

/**
 * Consumidor que falha DE PROPÓSITO nas duas primeiras tentativas,
 * para você observar o retry com backoff e o eventual sucesso.
 */
public class FlakyNotifier {

    private int tentativas = 0;

    public FlakyNotifier(EventBus bus) {
        bus.subscribe(UsuarioCadastrado.class, event -> {
            tentativas++;
            if (tentativas < 3) {
                // simula provedor de e-mail fora do ar
                throw new RuntimeException("Servidor de e-mail indisponível!");
            }
            System.out.println("[FLAKY] E-mail enviado na tentativa " + tentativas);
        });
    }
}