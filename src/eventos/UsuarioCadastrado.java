package eventos;

public class UsuarioCadastrado extends Event {

    // Constante de tópico: pode ser lida SEM criar instância
    public static final String TOPIC = "usuario.cadastrado";

    private final String usuarioId;
    private final String email;
    private final String nome;

    public UsuarioCadastrado(String usuarioId, String email, String nome) {
        this.usuarioId = usuarioId;
        this.email = email;
        this.nome = nome;
    }

    @Override
    public String topic() {
        return TOPIC; // reaproveita a constante
    }

    public String getUsuarioId() { return usuarioId; }
    public String getEmail()     { return email; }
    public String getNome()      { return nome; }
}