package com.sanadev.integracao.service;
import com.sanadev.integracao.domain.*;
import com.sanadev.integracao.integration.ErpGateway;
import com.sanadev.integracao.repository.*;
import com.sanadev.integracao.web.dto.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {
    private final PedidoRepository pedidos;
    private final EventoIntegracaoRepository eventos;
    private final ErpGateway erp;
    public PedidoService(PedidoRepository pedidos, EventoIntegracaoRepository eventos, ErpGateway erp) { this.pedidos = pedidos; this.eventos = eventos; this.erp = erp; }
    public List<PedidoResponse> listar() { return pedidos.findAll(Sort.by(Sort.Direction.DESC, "criadoEm")).stream().map(this::toResponse).toList(); }
    public PedidoResponse buscar(Long id) { return toResponse(entidade(id)); }
    public List<EventoIntegracao> historico(Long id) { entidade(id); return eventos.findByPedidoIdOrderByCriadoEmAsc(id); }

    @Transactional
    public PedidoResponse receber(PedidoRequest request) {
        var existente = pedidos.findByExternalId(request.externalId().trim());
        if (existente.isPresent()) return toResponse(existente.get());
        Pedido pedido = new Pedido();
        pedido.setExternalId(request.externalId().trim()); pedido.setClienteNome(request.clienteNome().trim());
        pedido.setClienteEmail(request.clienteEmail().trim().toLowerCase()); pedido.setValorTotal(request.valorTotal());
        pedido.setSimularFalha(request.falhaNaPrimeiraTentativa());
        pedidos.save(pedido); eventos.save(new EventoIntegracao(pedido.getId(), TipoEvento.RECEBIMENTO, "Pedido recebido e validado"));
        return integrar(pedido);
    }

    @Transactional
    public PedidoResponse reprocessar(Long id) {
        Pedido pedido = entidade(id);
        if (pedido.getStatus() != StatusPedido.ERRO) throw new RegraNegocioException("Somente pedidos com erro podem ser reprocessados");
        eventos.save(new EventoIntegracao(pedido.getId(), TipoEvento.REPROCESSAMENTO, "Reprocessamento solicitado"));
        return integrar(pedido);
    }

    private PedidoResponse integrar(Pedido pedido) {
        pedido.setStatus(StatusPedido.PROCESSANDO); pedido.setTentativas(pedido.getTentativas() + 1);
        pedido.setAtualizadoEm(LocalDateTime.now()); pedido.setUltimoErro(null);
        eventos.save(new EventoIntegracao(pedido.getId(), TipoEvento.TENTATIVA, "Tentativa " + pedido.getTentativas() + " de envio ao ERP"));
        try {
            String codigo = erp.enviarPedido(pedido);
            pedido.setStatus(StatusPedido.INTEGRADO); pedido.setErpCodigo(codigo);
            eventos.save(new EventoIntegracao(pedido.getId(), TipoEvento.SUCESSO, "Pedido integrado com código " + codigo));
        } catch (RuntimeException ex) {
            pedido.setStatus(StatusPedido.ERRO); pedido.setUltimoErro(ex.getMessage());
            eventos.save(new EventoIntegracao(pedido.getId(), TipoEvento.FALHA, ex.getMessage()));
        }
        pedido.setAtualizadoEm(LocalDateTime.now());
        return toResponse(pedidos.save(pedido));
    }

    private Pedido entidade(Long id) { return pedidos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado")); }
    private PedidoResponse toResponse(Pedido p) { return new PedidoResponse(p.getId(), p.getExternalId(), p.getClienteNome(), p.getClienteEmail(), p.getValorTotal(), p.getStatus(), p.getTentativas(), p.getErpCodigo(), p.getUltimoErro(), p.getCriadoEm(), p.getAtualizadoEm()); }
}
