package br.unitins.tp1.dto;

import java.util.List;

public record PaginaResponseDTO<T>(
    List<T> itens,
    int page,
    int size,
    long totalItens,
    int totalPaginas
) {

    public static <T> PaginaResponseDTO<T> of(List<T> itens, int page, int size, long totalItens) {
        int totalPaginas = (int) ((totalItens + size - 1) / size);
        return new PaginaResponseDTO<>(itens, page, size, totalItens, totalPaginas);
    }
}
