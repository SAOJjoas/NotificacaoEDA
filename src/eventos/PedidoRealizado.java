package eventos;

import java.math.BigDecimal;

public class PedidoRealizado extends Event {

    public static final String TOPIC = "pedido.realizado";

    private final String pedidoId;
    private final String usuarioId;
    private final BigDecimal valorTotal;

    public PedidoRealizado(String pedidoId, String usuarioId, BigDecimal valorTotal) {
        this.pedidoId = pedidoId;
        this.usuarioId = usuarioId;
        this.valorTotal = valorTotal;
    }

    @Override
    public String topic() {
        return TOPIC;
    }

    public String getPedidoId()     { return pedidoId; }
    public String getUsuarioId()    { return usuarioId; }
    public BigDecimal getValorTotal() { return valorTotal; }
}