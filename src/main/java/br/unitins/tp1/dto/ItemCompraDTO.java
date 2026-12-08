package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Item da compra: o preço nunca vem do cliente, é sempre obtido do produto no servidor
public record ItemCompraDTO(
        @NotNull(message = "O produto deve ser informado")
        Long mouseId,
        @NotNull(message = "A quantidade deve ser informada")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade
) {
}
