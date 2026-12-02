package com.sanadev.integracao.web.dto;
import com.sanadev.integracao.domain.StatusPedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record PedidoResponse(Long id, String externalId, String clienteNome, String clienteEmail, BigDecimal valorTotal,
    StatusPedido status, int tentativas, String erpCodigo, String ultimoErro, LocalDateTime criadoEm, LocalDateTime atualizadoEm) {}
