package eventos;

import com.google.gson.Gson;

/**
 * Evento de domínio como POJO. Viaja como JSON pela rede.
 * Envelope (id, timestamp, persistência) NÃO vai no payload:
 * mora nas propriedades AMQP da mensagem (ver CadastroService).
 */
public class UsuarioCadastrado {

    public static final String TOPIC = "usuario.cadastrado"; // vira routing key

    private static final Gson GSON = new Gson();

    private String usuarioId;
    private String email;
    private String nome;

    /** Construtor vazio exigido pelo Gson para deserializar. */
    public UsuarioCadastrado() { }

    public UsuarioCadastrado(String usuarioId, String email, String nome) {
        this.usuarioId = usuarioId;
        this.email = email;
        this.nome = nome;
    }

    public String toJson() { return GSON.toJson(this); }

    public static UsuarioCadastrado fromJson(String json) {
        return GSON.fromJson(json, UsuarioCadastrado.class);
    }

    public String getUsuarioId() { return usuarioId; }
    public String getEmail()     { return email; }
    public String getNome()      { return nome; }
}