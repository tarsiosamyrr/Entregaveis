package com.curso.lojavirtual.service;

import com.curso.lojavirtual.dto.ItemPedidoRequest;
import com.curso.lojavirtual.dto.ItemPedidoResponse;
import com.curso.lojavirtual.dto.PedidoRequest;
import com.curso.lojavirtual.dto.PedidoResponse;
import com.curso.lojavirtual.exception.AcessoNegadoException;
import com.curso.lojavirtual.exception.EstoqueInsuficienteException;
import com.curso.lojavirtual.exception.FieldErrorDetail;
import com.curso.lojavirtual.exception.ProdutoIndisponivelException;
import com.curso.lojavirtual.exception.RecursoNaoEncontradoException;
import com.curso.lojavirtual.exception.RequisicaoInvalidaException;
import com.curso.lojavirtual.model.ItemPedido;
import com.curso.lojavirtual.model.Pedido;
import com.curso.lojavirtual.model.Produto;
import com.curso.lojavirtual.model.Usuario;
import com.curso.lojavirtual.repository.PedidoRepository;
import com.curso.lojavirtual.repository.ProdutoRepository;
import com.curso.lojavirtual.repository.UsuarioRepository;
import com.curso.lojavirtual.security.UsuarioAutenticado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProdutoRepository produtoRepository,
                         UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public PedidoResponse criar(Long usuarioId, PedidoRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

        validarProdutosRepetidos(request.itens());

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);

        for (int i = 0; i < request.itens().size(); i++) {
            ItemPedidoRequest itemReq = request.itens().get(i);
            String campo = "itens[" + i + "].quantidade";

            Produto produto = produtoRepository.findByIdParaAtualizacao(itemReq.produtoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", itemReq.produtoId()));

            if (!Boolean.TRUE.equals(produto.getAtivo())) {
                throw new ProdutoIndisponivelException("itens[" + i + "].produtoId", produto.getNome());
            }
            if (produto.getEstoque() < itemReq.quantidade()) {
                throw new EstoqueInsuficienteException(campo, produto.getNome(),
                        produto.getEstoque(), itemReq.quantidade());
            }

            produto.setEstoque(produto.getEstoque() - itemReq.quantidade());

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemReq.quantidade());
            item.setPrecoUnitario(produto.getPreco());
            pedido.adicionarItem(item);
        }

        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id, UsuarioAutenticado solicitante) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
        
        if (!solicitante.isAdmin() && !pedido.getUsuario().getId().equals(solicitante.id())) {
            throw new AcessoNegadoException("Você só pode consultar os seus próprios pedidos.");
        }
        return toResponse(pedido);
    }

    private void validarProdutosRepetidos(List<ItemPedidoRequest> itens) {
        Set<Long> vistos = new HashSet<>();
        List<FieldErrorDetail> details = new ArrayList<>();
        for (int i = 0; i < itens.size(); i++) {
            if (!vistos.add(itens.get(i).produtoId())) {
                details.add(new FieldErrorDetail("itens[" + i + "].produtoId",
                        "Produto repetido no pedido. Some as quantidades em um único item."));
            }
        }
        if (!details.isEmpty()) {
            throw new RequisicaoInvalidaException("O pedido contém itens repetidos.", details);
        }
    }

    private PedidoResponse toResponse(Pedido pedido) {
        List<ItemPedidoResponse> itens = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : pedido.getItens()) {
            BigDecimal subtotal = item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));
            total = total.add(subtotal);
            itens.add(new ItemPedidoResponse(item.getProduto().getId(), item.getProduto().getNome(),
                    item.getQuantidade(), item.getPrecoUnitario(), subtotal));
        }
        return new PedidoResponse(pedido.getId(), pedido.getUsuario().getId(), pedido.getDataPedido(),
                pedido.getStatus().name(), itens, total);
    }
}
