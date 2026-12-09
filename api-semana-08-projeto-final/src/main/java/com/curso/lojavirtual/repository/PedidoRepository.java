package com.curso.lojavirtual.repository;

import com.curso.lojavirtual.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    boolean existsByUsuarioId(Long usuarioId);
}
