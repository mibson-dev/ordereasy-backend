package com.example.ordereasy.DTO;

import com.example.ordereasy.model.ItemPedido;

public record ItemPedidoResponseDTO(
        Long id,
        Long produtoId,
        String nomeProduto,
        Double precoProduto,
        Integer quantidade
) {
    public ItemPedidoResponseDTO(ItemPedido item) {
        this(item.getId(), item.getProduto().getId(),
                item.getProduto().getNome(), item.getProduto().getPreco(),
                item.getQuantidade());
    }
}