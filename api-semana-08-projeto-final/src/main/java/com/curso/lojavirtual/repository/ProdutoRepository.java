package com.curso.lojavirtual.repository;

import com.curso.lojavirtual.model.Produto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * JpaSpecificationExecutor permite montar o WHERE dinamicamente (só com os filtros enviados)
 * e já devolve a página pronta: findAll(spec, pageable) gera
 * SELECT ... WHERE ... ORDER BY ... LIMIT ? OFFSET ?   +   SELECT COUNT(*) ... WHERE ...
 */
public interface ProdutoRepository extends JpaRepository<Produto, Long>, JpaSpecificationExecutor<Produto> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> findByIdParaAtualizacao(@Param("id") Long id);
}
