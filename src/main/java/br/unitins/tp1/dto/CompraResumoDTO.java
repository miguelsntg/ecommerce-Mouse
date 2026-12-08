package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.unitins.tp1.model.Compra;
import br.unitins.tp1.model.StatusCompra;

// DTO do histórico de compras: apenas o necessário para listar
public record CompraResumoDTO(
        Long id,
        LocalDateTime data,
        StatusCompra status,
        BigDecimal total,
        Integer quantidadeItens
) {

    public static CompraResumoDTO fromEntity(Compra compra) {
        return new CompraResumoDTO(
                compra.getId(),
                compra.getData(),
                compra.getStatus(),
                compra.getTotal(),
                compra.getItens().size()
        );
    }
}
