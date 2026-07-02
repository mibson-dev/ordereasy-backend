package com.example.ordereasy.controller;

import com.example.ordereasy.DTO.ProdutoRequestDTO;
import com.example.ordereasy.DTO.ProdutoResponseDTO;
import com.example.ordereasy.repositories.ItemPedidoRepository;
import com.example.ordereasy.services.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private ItemPedidoRepository itemPedidoRepository;

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody @Valid ProdutoRequestDTO dto) {
        return ResponseEntity.status(201).body(produtoService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<Page<ProdutoResponseDTO>> listar(
            @RequestParam(required = false) Boolean admin,
            Pageable pageable
    ) {
        if (Boolean.TRUE.equals(admin)) {
            return ResponseEntity.ok(produtoService.listarTodos(pageable));
        }
        return ResponseEntity.ok(produtoService.listarDisponiveis(pageable));
    }

    @PatchMapping("/{id}/alternar-estado")
    public ResponseEntity<ProdutoResponseDTO> alternarEstado(@PathVariable Long id) {
        return ResponseEntity.ok(produtoService.alternarEstado(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ProdutoRequestDTO dto
    ) {
        return ResponseEntity.ok(produtoService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        produtoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}