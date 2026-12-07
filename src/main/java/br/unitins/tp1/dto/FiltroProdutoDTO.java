package br.unitins.tp1.dto;

// Filtros opcionais da busca da vitrine, recebidos como texto da query string.
// A conversão (tipo e preços) é feita no service para responder 400 com mensagem clara.
public record FiltroProdutoDTO(
    String nome,
    String marca,
    String tipo,
    String precoMin,
    String precoMax
) {
}
