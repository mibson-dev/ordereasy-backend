package com.example.ordereasy.DTO;

import com.example.ordereasy.model.Pedido;
import com.example.ordereasy.model.StatusPedido;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        String nomeCliente,
        String telefone,
        LocalDate dataRetirada,
        String observacao,
        StatusPedido status,
        LocalDateTime dataCriacao,
        List<ItemPedidoResponseDTO> itens,
        Double total
) {
    public PedidoResponseDTO(Pedido pedido) {
        this(
                pedido.getId(),
                pedido.getNomeCliente(),
                pedido.getTelefone(),
                pedido.getDataRetirada(),
                pedido.getObservacao(),
                pedido.getStatus(),
                pedido.getDataCriacao(),
                pedido.getItens().stream().map(ItemPedidoResponseDTO::new).toList(),
                pedido.getItens().stream()
                        .mapToDouble(i -> i.getProduto().getPreco() * i.getQuantidade())
                        .sum()
        );
    }
}