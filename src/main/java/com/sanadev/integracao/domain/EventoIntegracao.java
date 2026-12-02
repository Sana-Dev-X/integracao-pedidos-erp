package com.sanadev.integracao.domain;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "eventos_integracao")
public class EventoIntegracao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "pedido_id", nullable = false) private Long pedidoId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private TipoEvento tipo;
    @Column(nullable = false, length = 500) private String mensagem;
    @Column(name = "criado_em", nullable = false) private LocalDateTime criadoEm = LocalDateTime.now();
    public EventoIntegracao() {}
    public EventoIntegracao(Long pedidoId, TipoEvento tipo, String mensagem) { this.pedidoId = pedidoId; this.tipo = tipo; this.mensagem = mensagem; }
    public Long getId() { return id; }
    public Long getPedidoId() { return pedidoId; }
    public TipoEvento getTipo() { return tipo; }
    public String getMensagem() { return mensagem; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
