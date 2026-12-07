package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.model.TipoMouse;

// DTO da vitrine para listagem: apenas o necessário para exibir o produto em uma lista
public record MouseResumoDTO(
    Long id,
    String marca,
    String modelo,
    TipoMouse tipo,
    BigDecimal preco,
    Boolean disponivel
) {

    public static MouseResumoDTO fromEntity(Mouse mouse) {
        return new MouseResumoDTO(
            mouse.getId(),
            mouse.getMarca().getNome(),
            mouse.getModelo(),
            mouse.getTipo(),
            mouse.getPreco(),
            mouse.getEstoque() != null && mouse.getEstoque() > 0
        );
    }
}
