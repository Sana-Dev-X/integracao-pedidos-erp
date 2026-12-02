package com.sanadev.integracao;
import com.sanadev.integracao.domain.StatusPedido;
import com.sanadev.integracao.repository.PedidoRepository;
import com.sanadev.integracao.service.PedidoService;
import com.sanadev.integracao.web.dto.PedidoRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class IntegracaoPedidosTest {
    @Autowired PedidoService service;
    @Autowired PedidoRepository repository;
    @Autowired MockMvc mvc;

    @Test void exigeAutenticacao() throws Exception { mvc.perform(get("/api/pedidos")).andExpect(status().isUnauthorized()); }

    @Test void garanteIdempotenciaPorIdentificadorExterno() {
        var request = new PedidoRequest("TESTE-IDEMPOTENTE", "Cliente Teste", "cliente@teste.local", new BigDecimal("99.90"), false);
        var primeiro = service.receber(request); var segundo = service.receber(request);
        assertEquals(primeiro.id(), segundo.id()); assertEquals(1, repository.findByExternalId("TESTE-IDEMPOTENTE").stream().count());
    }

    @Test void registraFalhaEPermiteReprocessamento() {
        var recebido = service.receber(new PedidoRequest("TESTE-REPROCESSAR", "Cliente Teste", "cliente@teste.local", new BigDecimal("150"), true));
        assertEquals(StatusPedido.ERRO, recebido.status()); assertNotNull(recebido.ultimoErro());
        var reprocessado = service.reprocessar(recebido.id());
        assertEquals(StatusPedido.INTEGRADO, reprocessado.status()); assertEquals(2, reprocessado.tentativas());
        assertTrue(service.historico(recebido.id()).size() >= 6);
    }

    @Test void naoReprocessaPedidoIntegrado() {
        var integrado = service.receber(new PedidoRequest("TESTE-INTEGRADO", "Cliente Teste", "cliente@teste.local", new BigDecimal("150"), false));
        assertThrows(com.sanadev.integracao.service.RegraNegocioException.class, () -> service.reprocessar(integrado.id()));
    }

    @Test void validaDadosDeEntrada() throws Exception {
        String json = "{\"externalId\":\"TESTE-INVALIDO\",\"clienteNome\":\"Cliente\",\"clienteEmail\":\"email-invalido\",\"valorTotal\":-1}";
        mvc.perform(post("/api/pedidos").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isBadRequest());
    }
}
