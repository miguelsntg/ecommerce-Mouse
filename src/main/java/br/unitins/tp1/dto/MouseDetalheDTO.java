package br.unitins.tp1.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;

import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.model.MouseErgonomico;
import br.unitins.tp1.model.MouseGamer;
import br.unitins.tp1.model.Switch;
import br.unitins.tp1.model.TipoMouse;

// DTO da vitrine para a página do produto.
// Campos nulos são omitidos: DPI/polling só aparecem no gamer e "vertical" só no ergonômico.
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MouseDetalheDTO(
    Long id,
    String marca,
    String modelo,
    TipoMouse tipo,
    BigDecimal preco,
    Boolean disponivel,
    String sensor,
    String fabricanteSensor,
    Switch tipoSwitch,
    Integer dpiMaximo,
    Integer taxaPollingHz,
    Boolean vertical,
    BaseCarregamentoVitrineDTO baseCarregamento,
    Integer estoque
) {

    public static MouseDetalheDTO fromEntity(Mouse mouse) {
        Integer dpiMaximo = null;
        Integer taxaPollingHz = null;
        Boolean vertical = null;

        if (mouse instanceof MouseGamer gamer) {
            dpiMaximo = gamer.getDpiMaximo();
            taxaPollingHz = gamer.getTaxaPollingHz();
        } else if (mouse instanceof MouseErgonomico ergonomico) {
            vertical = ergonomico.getVertical();
        }

        return new MouseDetalheDTO(
            mouse.getId(),
            mouse.getMarca().getNome(),
            mouse.getModelo(),
            mouse.getTipo(),
            mouse.getPreco(),
            mouse.getEstoque() != null && mouse.getEstoque() > 0,
            mouse.getSensor().getNome(),
            mouse.getSensor().getFabricante(),
            mouse.getTipoSwitch(),
            dpiMaximo,
            taxaPollingHz,
            vertical,
            BaseCarregamentoVitrineDTO.fromEntity(mouse.getBaseCarregamento()),
            mouse.getEstoque()
        );
    }
}
