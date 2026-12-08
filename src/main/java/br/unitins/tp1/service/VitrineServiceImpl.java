package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.dto.MouseDetalheDTO;
import br.unitins.tp1.dto.MouseResumoDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.model.TipoMouse;
import br.unitins.tp1.repository.MouseRepository;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class VitrineServiceImpl implements VitrineService {

    public static final int TAMANHO_MAXIMO_PAGINA = 100;

    @Inject
    MouseRepository repository;

    @Override
    public PaginaResponseDTO<MouseResumoDTO> buscarProdutos(FiltroProdutoDTO filtro, int page, int size) {
        if (page < 0) {
            throw new ValidationException("page", "A página deve ser maior ou igual a 0");
        }
        if (size < 1 || size > TAMANHO_MAXIMO_PAGINA) {
            throw new ValidationException("size", "O tamanho da página deve estar entre 1 e " + TAMANHO_MAXIMO_PAGINA);
        }

        TipoMouse tipo = converterTipo(filtro.tipo());
        BigDecimal precoMin = converterPreco("precoMin", filtro.precoMin());
        BigDecimal precoMax = converterPreco("precoMax", filtro.precoMax());
        if (precoMin != null && precoMax != null && precoMin.compareTo(precoMax) > 0) {
            throw new ValidationException("precoMin", "O preço mínimo não pode ser maior que o preço máximo");
        }

        PanacheQuery<Mouse> query = repository.buscarVitrine(
                textoOuNull(filtro.nome()), textoOuNull(filtro.marca()), tipo, precoMin, precoMax);

        List<MouseResumoDTO> itens = query.page(Page.of(page, size)).list().stream()
                .map(MouseResumoDTO::fromEntity)
                .toList();

        return PaginaResponseDTO.of(itens, page, size, query.count());
    }

    @Override
    public MouseDetalheDTO buscarProdutoPorId(Long id) {
        Mouse mouse = repository.findAtivoById(id);
        return mouse == null ? null : MouseDetalheDTO.fromEntity(mouse);
    }

    private TipoMouse converterTipo(String tipo) {
        String valor = textoOuNull(tipo);
        if (valor == null) {
            return null;
        }
        try {
            return TipoMouse.valueOf(valor.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("tipo",
                    "Tipo inválido. Valores aceitos: " + Arrays.toString(TipoMouse.values()));
        }
    }

    private BigDecimal converterPreco(String campo, String preco) {
        String valor = textoOuNull(preco);
        if (valor == null) {
            return null;
        }
        BigDecimal convertido;
        try {
            convertido = new BigDecimal(valor);
        } catch (NumberFormatException e) {
            throw new ValidationException(campo, "Preço inválido");
        }
        if (convertido.signum() < 0) {
            throw new ValidationException(campo, "O preço não pode ser negativo");
        }
        return convertido;
    }

    private String textoOuNull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
