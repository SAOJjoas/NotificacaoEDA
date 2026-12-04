package eventos;

import com.google.gson.Gson;

public class PedidoRealizado {

    public static final String TOPIC = "pedido.realizado";

    private static final Gson GSON = new Gson();

    private String pedidoId;
    private String usuarioId;
    private String valorTotal; // String para simplificar a serialização

    public PedidoRealizado() { }

    public PedidoRealizado(String pedidoId, String usuarioId, String valorTotal) {
        this.pedidoId = pedidoId;
        this.usuarioId = usuarioId;
        this.valorTotal = valorTotal;
    }

    public String toJson() { return GSON.toJson(this); }

    public static PedidoRealizado fromJson(String json) {
        return GSON.fromJson(json, PedidoRealizado.class);
    }

    public String getPedidoId()   { return pedidoId; }
    public String getUsuarioId()  { return usuarioId; }
    public String getValorTotal() { return valorTotal; }
}