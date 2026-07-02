package com.example.ordereasy.DTO;

import com.example.ordereasy.model.Produto;

public record ProdutoResponseDTO(
        Long id,
        String nome,
        String descricao,
        Double preco,
        String imagemUrl,
        Boolean disponivel
) {
    public ProdutoResponseDTO(Produto produto) {
        this(produto.getId(), produto.getNome(), produto.getDescricao(),
                produto.getPreco(), produto.getImagemUrl(), produto.getDisponivel());
    }
}