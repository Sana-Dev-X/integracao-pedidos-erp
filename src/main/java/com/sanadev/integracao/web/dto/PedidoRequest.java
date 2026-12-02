package com.sanadev.integracao.web.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record PedidoRequest(
    @NotBlank @Size(max = 80) String externalId,
    @NotBlank @Size(max = 120) String clienteNome,
    @NotBlank @Email @Size(max = 160) String clienteEmail,
    @NotNull @DecimalMin("0.01") BigDecimal valorTotal,
    boolean falhaNaPrimeiraTentativa
) {}
