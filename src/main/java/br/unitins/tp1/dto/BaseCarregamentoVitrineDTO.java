package br.unitins.tp1.dto;

import br.unitins.tp1.model.BaseCarregamento;

// Base de carregamento exibida na vitrine (sem id interno)
public record BaseCarregamentoVitrineDTO(
    String modelo,
    Integer potenciaWatts,
    String tipoConexao
) {

    public static BaseCarregamentoVitrineDTO fromEntity(BaseCarregamento base) {
        if (base == null) {
            return null;
        }
        return new BaseCarregamentoVitrineDTO(
            base.getModelo(),
            base.getPotenciaWatts(),
            base.getTipoConexao()
        );
    }
}
