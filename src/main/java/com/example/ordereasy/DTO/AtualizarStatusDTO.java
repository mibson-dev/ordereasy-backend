package com.example.ordereasy.DTO;

import com.example.ordereasy.model.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusDTO(
        @NotNull StatusPedido status
) {}