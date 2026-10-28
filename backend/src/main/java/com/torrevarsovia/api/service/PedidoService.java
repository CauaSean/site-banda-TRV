package com.torrevarsovia.api.service;

import com.torrevarsovia.api.domain.entity.Pedido;
import com.torrevarsovia.api.domain.enums.StatusPedido;
import com.torrevarsovia.api.dto.CheckoutDTOs.CheckoutRequest;
import com.torrevarsovia.api.dto.CheckoutDTOs.CheckoutResponse;
import com.torrevarsovia.api.dto.CheckoutDTOs.ItemCheckoutRequest;
import com.torrevarsovia.api.exception.RecursoNaoEncontradoException;
import com.torrevarsovia.api.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CalculadoraPedidoService calculadoraPedidoService;
    private final EstoqueService estoqueService;
    private final MercadoPagoService mercadoPagoService;
    private final IdempotenciaService idempotenciaService;

    @Transactional
    public CheckoutResponse processarCheckout(CheckoutRequest request, String chaveIdempotencia) {
        // 1. Verificação de Idempotência: Se já processou essa chave, retorna a mesma resposta sem reprocessar
        if (chaveIdempotencia != null && !chaveIdempotencia.isBlank()) {
            Optional<CheckoutResponse> respostaExistente =
                    idempotenciaService.buscarResposta(chaveIdempotencia, CheckoutResponse.class);
            if (respostaExistente.isPresent()) {
                return respostaExistente.get();
            }
        }

        // 2. Validação e cálculo seguro dos preços no Banco de Dados
        CalculadoraPedidoService.CalculoResultado resultadoCalculo =
                calculadoraPedidoService.calcularEValidarItens(request.itens());

        // 3. Reserva atômica de estoque (Lock pessimista no PostgreSQL)
        for (ItemCheckoutRequest itemReq : request.itens()) {
            estoqueService.decrementarEstoqueComLock(itemReq.variacaoId(), itemReq.quantidade());
        }

        // 4. Criação do Pedido
        Pedido pedido = new Pedido();
        pedido.setCodigoReferencia("TV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setValorTotal(resultadoCalculo.valorTotal());
        pedido.setClienteNome(request.clienteNome());
        pedido.setClienteEmail(request.clienteEmail());
        pedido.setClienteTelefone(request.clienteTelefone());
        pedido.setClienteEndereco(request.clienteEndereco());
        pedido.setChaveIdempotencia(chaveIdempotencia);

        resultadoCalculo.itensValidados().forEach(pedido::adicionarItem);
        pedido = pedidoRepository.save(pedido);

        // 5. Criação da Preferência no Mercado Pago
        MercadoPagoService.PreferenciaResultado preferencia = mercadoPagoService.criarPreferencia(pedido);
        pedido.setMpPreferenceId(preferencia.preferenceId());
        pedidoRepository.save(pedido);

        // 6. Montagem do Response para o Frontend
        CheckoutResponse response = new CheckoutResponse(
                pedido.getId(),
                pedido.getCodigoReferencia(),
                pedido.getValorTotal(),
                preferencia.preferenceId(),
                preferencia.initPoint(),
                pedido.getStatus().name()
        );

        // 7. Salva a resposta na tabela de idempotência
        if (chaveIdempotencia != null && !chaveIdempotencia.isBlank()) {
            idempotenciaService.salvarResposta(chaveIdempotencia, response, 200);
        }

        return response;
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado: " + id));
    }

    public Pedido buscarPorReferencia(String codigoReferencia) {
        return pedidoRepository.findByCodigoReferencia(codigoReferencia)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado: " + codigoReferencia));
    }

    @Transactional
    public void atualizarStatusPagamento(String codigoReferencia, StatusPedido novoStatus, String paymentId) {
        Pedido pedido = buscarPorReferencia(codigoReferencia);
        pedido.setStatus(novoStatus);
        pedido.setMpPaymentId(paymentId);

        // Se o pagamento for cancelado ou rejeitado, estornamos o estoque reservado
        if (novoStatus == StatusPedido.CANCELADO || novoStatus == StatusPedido.FALHA) {
            pedido.getItens().forEach(item ->
                    estoqueService.estornarEstoque(item.getVariacao().getId(), item.getQuantidade())
            );
        }

        pedidoRepository.save(pedido);
    }
}
