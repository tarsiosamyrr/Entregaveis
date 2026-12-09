package com.curso.lojavirtual.repository;

import com.curso.lojavirtual.model.Produto;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class ProdutoSpecifications {

    private ProdutoSpecifications() {
    }

    public static Specification<Produto> todos() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<Produto> categoria(String slug) {
        return (root, query, cb) ->
                cb.equal(cb.lower(root.join("categoria").get("slug")), slug.trim().toLowerCase());
    }

    public static Specification<Produto> ativo(Boolean ativo) {
        return (root, query, cb) -> cb.equal(root.get("ativo"), ativo);
    }

    public static Specification<Produto> precoMinimo(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("preco"), min);
    }

    public static Specification<Produto> precoMaximo(BigDecimal max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("preco"), max);
    }
    
    public static Specification<Produto> busca(String termo) {
        String escapado = termo.trim().toLowerCase()
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        String padrao = "%" + escapado + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("nome")), padrao, '\\'),
                cb.like(cb.lower(root.get("descricao")), padrao, '\\'));
    }
}
