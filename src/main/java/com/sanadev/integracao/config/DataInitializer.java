package com.sanadev.integracao.config;
import com.sanadev.integracao.repository.PedidoRepository;
import com.sanadev.integracao.service.PedidoService;
import com.sanadev.integracao.web.dto.PedidoRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import java.math.BigDecimal;
@Configuration
public class DataInitializer {
    @Bean CommandLineRunner seed(PedidoRepository repository, PedidoService service) {
        return args -> {
            if (repository.count() > 0) return;
            service.receber(new PedidoRequest("PED-DEMO-001", "Loja Horizonte", "contato@horizonte.test", new BigDecimal("349.90"), false));
            service.receber(new PedidoRequest("PED-DEMO-002", "Mercado Central", "compras@central.test", new BigDecimal("128.50"), true));
        };
    }
}
