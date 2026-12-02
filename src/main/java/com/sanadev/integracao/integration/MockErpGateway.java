package com.sanadev.integracao.integration;
import com.sanadev.integracao.domain.Pedido;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class MockErpGateway implements ErpGateway {
    @Override public String enviarPedido(Pedido pedido) {
        if (pedido.isSimularFalha() && pedido.getTentativas() == 1) throw new IllegalStateException("ERP indisponível na primeira tentativa (falha simulada)");
        return "ERP-" + UUID.nameUUIDFromBytes(pedido.getExternalId().getBytes()).toString().substring(0, 8).toUpperCase();
    }
}
