package com.curso.lojavirtual.service;

import com.curso.lojavirtual.dto.ProdutoRequest;
import com.curso.lojavirtual.dto.ProdutoResponse;
import com.curso.lojavirtual.exception.ProdutoEmUsoException;
import com.curso.lojavirtual.exception.RecursoNaoEncontradoException;
import com.curso.lojavirtual.model.Categoria;
import com.curso.lojavirtual.model.Produto;
import com.curso.lojavirtual.repository.CategoriaRepository;
import com.curso.lojavirtual.repository.ItemPedidoRepository;
import com.curso.lojavirtual.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    public ProdutoService(ProdutoRepository produtoRepository,
                          CategoriaRepository categoriaRepository,
                          ItemPedidoRepository itemPedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.itemPedidoRepository = itemPedidoRepository;
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest request) {
        Produto produto = new Produto();
        preencher(produto, request);
        return toResponse(produtoRepository.save(produto));
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscarEntidade(id);
        preencher(produto, request);
        return toResponse(produtoRepository.save(produto));
    }

    @Transactional
    public void remover(Long id) {
        if (!produtoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Produto", id);
        }
        if (itemPedidoRepository.existsByProdutoId(id)) {
            throw new ProdutoEmUsoException(id);
        }
        produtoRepository.deleteById(id);
    }

    private Produto buscarEntidade(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    private void preencher(Produto produto, ProdutoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", request.categoriaId()));
        produto.setNome(request.nome().trim());
        produto.setDescricao(request.descricao());
        produto.setPreco(request.preco());
        produto.setEstoque(request.estoque());
        produto.setAtivo(request.ativo() == null ? Boolean.TRUE : request.ativo());
        produto.setCategoria(categoria);
    }

    static ProdutoResponse toResponse(Produto p) {
        return new ProdutoResponse(p.getId(), p.getNome(), p.getDescricao(), p.getPreco(), p.getEstoque(),
                p.getAtivo(), p.getCategoria().getNome(), p.getCategoria().getSlug());
    }
}
