package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.Compra;
import br.unitins.tp1.model.EnderecoEntrega;
import br.unitins.tp1.model.ItemCompra;
import br.unitins.tp1.model.StatusCompra;

// DTO de detalhe da compra: itens com preço unitário da época e endereço de entrega usado
public record CompraDetalheDTO(
        Long id,
        LocalDateTime data,
        StatusCompra status,
        BigDecimal total,
        Endereco enderecoEntrega,
        List<Item> itens
) {

    public record Endereco(
            String cep,
            String logradouro,
            String numero,
            String complemento,
            String bairro,
            String cidade,
            String estado
    ) {

        static Endereco fromEntity(EnderecoEntrega endereco) {
            return new Endereco(
                    endereco.getCep(),
                    endereco.getLogradouro(),
                    endereco.getNumero(),
                    endereco.getComplemento(),
                    endereco.getBairro(),
                    endereco.getCidade(),
                    endereco.getEstado()
            );
        }
    }

    public record Item(
            Long mouseId,
            String modelo,
            Integer quantidade,
            BigDecimal precoUnitario,
            BigDecimal subtotal
    ) {

        static Item fromEntity(ItemCompra item) {
            return new Item(
                    item.getMouse().getId(),
                    item.getMouse().getModelo(),
                    item.getQuantidade(),
                    item.getPrecoUnitario(),
                    item.getSubtotal()
            );
        }
    }

    public static CompraDetalheDTO fromEntity(Compra compra) {
        return new CompraDetalheDTO(
                compra.getId(),
                compra.getData(),
                compra.getStatus(),
                compra.getTotal(),
                Endereco.fromEntity(compra.getEnderecoEntrega()),
                compra.getItens().stream().map(Item::fromEntity).toList()
        );
    }
}
