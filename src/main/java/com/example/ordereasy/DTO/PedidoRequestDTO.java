package com.example.ordereasy.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record PedidoRequestDTO(
        @NotBlank String nomeCliente,
        @NotBlank String telefone,
        @NotNull LocalDate dataRetirada,
        String observacao,
        @NotEmpty @Valid List<ItemPedidoRequestDTO> itens
) {}