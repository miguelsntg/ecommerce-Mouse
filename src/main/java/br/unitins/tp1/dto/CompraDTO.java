package br.unitins.tp1.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CompraDTO(
        @NotNull(message = "O endereço de entrega deve ser informado")
        Long enderecoId,
        @NotEmpty(message = "A compra deve conter ao menos um item")
        List<@NotNull(message = "O item não pode ser nulo") @Valid ItemCompraDTO> itens
) {
}
