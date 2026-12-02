package com.sanadev.integracao.repository;
import com.sanadev.integracao.domain.EventoIntegracao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EventoIntegracaoRepository extends JpaRepository<EventoIntegracao, Long> { List<EventoIntegracao> findByPedidoIdOrderByCriadoEmAsc(Long pedidoId); }
