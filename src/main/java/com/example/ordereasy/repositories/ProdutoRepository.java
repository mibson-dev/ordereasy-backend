package com.example.ordereasy.repositories;

import com.example.ordereasy.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    Page<Produto> findByDisponivel(Boolean disponivel, Pageable pageable);
}