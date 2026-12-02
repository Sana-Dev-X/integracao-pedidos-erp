package com.sanadev.integracao.repository;
import com.sanadev.integracao.domain.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PedidoRepository extends JpaRepository<Pedido, Long> { Optional<Pedido> findByExternalId(String externalId); }
