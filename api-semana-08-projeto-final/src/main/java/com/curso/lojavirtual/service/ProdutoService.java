package com.curso.lojavirtual.service;

import com.curso.lojavirtual.dto.ProdutoFiltro;
import com.curso.lojavirtual.dto.ProdutoRequest;
import com.curso.lojavirtual.dto.ProdutoResponse;
import com.curso.lojavirtual.exception.ParametroInvalidoException;
import com.curso.lojavirtual.exception.ProdutoEmUsoException;
import com.curso.lojavirtual.exception.RecursoNaoEncontradoException;
import com.curso.lojavirtual.model.Categoria;
import com.curso.lojavirtual.model.Produto;
import com.curso.lojavirtual.repository.CategoriaRepository;
import com.curso.lojavirtual.repository.ItemPedidoRepository;
import com.curso.lojavirtual.repository.ProdutoRepository;
import com.curso.lojavirtual.repository.ProdutoSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class ProdutoService {

    public static final int LIMITE_MAXIMO = 100;

    private static final Map<String, String> CAMPOS_ORDENACAO = Map.of(
            "id", "id",
            "nome", "nome",
            "preco", "preco",
            "estoque", "estoque",
            "criadoEm", "criadoEm");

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
    public Page<ProdutoResponse> listar(int page, int limit, String sort, String order, ProdutoFiltro filtro) {
        validarPaginacao(page, limit);
        Sort ordenacao = montarOrdenacao(sort, order);
        Pageable pageable = PageRequest.of(page - 1, limit, ordenacao);

        Specification<Produto> spec = montarFiltros(filtro);
        return produtoRepository.findAll(spec, pageable).map(ProdutoService::toResponse);
    }

    public static int limiteEfetivo(int limit) {
        return Math.min(limit, LIMITE_MAXIMO);
    }

    private void validarPaginacao(int page, int limit) {
        if (page < 1) {
            throw new ParametroInvalidoException("page", "A página deve ser maior ou igual a 1.");
        }
        if (limit < 1) {
            throw new ParametroInvalidoException("limit", "O limite deve ser maior ou igual a 1.");
        }
    }

    private Sort montarOrdenacao(String sort, String order) {
        String campo = CAMPOS_ORDENACAO.get(sort);
        if (campo == null) {
            throw new ParametroInvalidoException("sort",
                    "Ordenação por '" + sort + "' não é permitida. Use: " + String.join(", ", CAMPOS_ORDENACAO.keySet()) + ".");
        }
        Sort.Direction direcao;
        if ("asc".equalsIgnoreCase(order)) {
            direcao = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(order)) {
            direcao = Sort.Direction.DESC;
        } else {
            throw new ParametroInvalidoException("order", "Use 'asc' ou 'desc'.");
        }
        Sort ordenacao = Sort.by(direcao, campo);
   
        if (!campo.equals("id")) {
            ordenacao = ordenacao.and(Sort.by(Sort.Direction.ASC, "id"));
        }
        return ordenacao;
    }

    private Specification<Produto> montarFiltros(ProdutoFiltro f) {
        BigDecimal min = f.minPrice();
        BigDecimal max = f.maxPrice();
        if (min != null && min.signum() < 0) {
            throw new ParametroInvalidoException("minPrice", "O preço mínimo não pode ser negativo.");
        }
        if (max != null && max.signum() < 0) {
            throw new ParametroInvalidoException("maxPrice", "O preço máximo não pode ser negativo.");
        }
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new ParametroInvalidoException("minPrice", "O preço mínimo não pode ser maior que o máximo.");
        }

        Specification<Produto> spec = ProdutoSpecifications.todos();
        if (f.categoria() != null && !f.categoria().isBlank()) {
            spec = spec.and(ProdutoSpecifications.categoria(f.categoria()));
        }
        if (f.ativo() != null) {
            spec = spec.and(ProdutoSpecifications.ativo(f.ativo()));
        }
        if (min != null) {
            spec = spec.and(ProdutoSpecifications.precoMinimo(min));
        }
        if (max != null) {
            spec = spec.and(ProdutoSpecifications.precoMaximo(max));
        }
        if (f.search() != null && !f.search().isBlank()) {
            spec = spec.and(ProdutoSpecifications.busca(f.search()));
        }
        return spec;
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
