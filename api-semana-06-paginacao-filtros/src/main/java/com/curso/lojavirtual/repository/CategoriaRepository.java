package com.curso.lojavirtual.repository;

import com.curso.lojavirtual.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
