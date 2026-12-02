package com.sanadev.integracao.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "pedidos")
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "external_id", nullable = false, unique = true, length = 80) private String externalId;
    @Column(name = "cliente_nome", nullable = false, length = 120) private String clienteNome;
    @Column(name = "cliente_email", nullable = false, length = 160) private String clienteEmail;
    @Column(name = "valor_total", nullable = false, precision = 12, scale = 2) private BigDecimal valorTotal;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private StatusPedido status = StatusPedido.RECEBIDO;
    @Column(nullable = false) private int tentativas = 0;
    @Column(name = "erp_codigo", length = 80) private String erpCodigo;
    @Column(name = "ultimo_erro", length = 500) private String ultimoErro;
    @Column(name = "simular_falha", nullable = false) private boolean simularFalha;
    @Column(name = "criado_em", nullable = false) private LocalDateTime criadoEm = LocalDateTime.now();
    @Column(name = "atualizado_em", nullable = false) private LocalDateTime atualizadoEm = LocalDateTime.now();

    public Long getId() { return id; }
    public String getExternalId() { return externalId; }
    public void setExternalId(String v) { externalId = v; }
    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String v) { clienteNome = v; }
    public String getClienteEmail() { return clienteEmail; }
    public void setClienteEmail(String v) { clienteEmail = v; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal v) { valorTotal = v; }
    public StatusPedido getStatus() { return status; }
    public void setStatus(StatusPedido v) { status = v; }
    public int getTentativas() { return tentativas; }
    public void setTentativas(int v) { tentativas = v; }
    public String getErpCodigo() { return erpCodigo; }
    public void setErpCodigo(String v) { erpCodigo = v; }
    public String getUltimoErro() { return ultimoErro; }
    public void setUltimoErro(String v) { ultimoErro = v; }
    public boolean isSimularFalha() { return simularFalha; }
    public void setSimularFalha(boolean v) { simularFalha = v; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime v) { atualizadoEm = v; }
}
