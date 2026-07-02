package com.example.ordereasy.repositories;

import com.example.ordereasy.model.Pedido;
import com.example.ordereasy.model.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Page<Pedido> findByStatus(StatusPedido status, Pageable pageable);
    Page<Pedido> findAllByOrderByDataCriacaoDesc(Pageable pageable);
}