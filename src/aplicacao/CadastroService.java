package aplicacao;

import java.util.UUID;

import bus.EventBus;
import eventos.UsuarioCadastrado;

/**
 * Serviço de negócio (produtor). NÃO conhece EmailNotifier, PushNotifier,
 * AuditLogger nem FlakyNotifier — conhece apenas o EventBus.
 * Se amanhã surgir um consumidor de SMS, NENHUMA linha daqui muda.
 */
public class CadastroService {

    private final EventBus bus;

    public CadastroService(EventBus bus) {
        this.bus = bus;
    }

    public void cadastrarUsuario(String nome, String email) {
        String usuarioId = UUID.randomUUID().toString();
        // ...aqui salvaria o usuário no banco de dados...

        // Em vez de CHAMAR os notificadores, apenas PUBLICA o fato ocorrido:
        bus.publish(new UsuarioCadastrado(usuarioId, email, nome));
    }
}