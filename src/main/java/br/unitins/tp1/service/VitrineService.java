package br.unitins.tp1.service;

import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.dto.MouseDetalheDTO;
import br.unitins.tp1.dto.MouseResumoDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;

public interface VitrineService {
    PaginaResponseDTO<MouseResumoDTO> buscarProdutos(FiltroProdutoDTO filtro, int page, int size);

    // Retorna null quando o produto não existe
    MouseDetalheDTO buscarProdutoPorId(Long id);
}
