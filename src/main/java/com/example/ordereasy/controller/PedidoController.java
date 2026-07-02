package com.example.ordereasy.controller;

import com.example.ordereasy.DTO.AtualizarStatusDTO;
import com.example.ordereasy.DTO.PedidoRequestDTO;
import com.example.ordereasy.DTO.PedidoResponseDTO;
import com.example.ordereasy.model.StatusPedido;
import com.example.ordereasy.services.PedidoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> criar(@RequestBody @Valid PedidoRequestDTO dto) {
        return ResponseEntity.status(201).body(pedidoService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<Page<PedidoResponseDTO>> listar(
            @RequestParam(required = false) StatusPedido status,
            Pageable pageable
    ) {
        if (status != null) {
            return ResponseEntity.ok(pedidoService.listarPorStatus(status, pageable));
        }
        return ResponseEntity.ok(pedidoService.listarTodos(pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @RequestBody @Valid AtualizarStatusDTO dto
    ) {
        return ResponseEntity.ok(pedidoService.atualizarStatus(id, dto));
    }
}