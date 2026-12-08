package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.ItemCompraDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Compra;
import br.unitins.tp1.model.EnderecoCliente;
import br.unitins.tp1.model.EnderecoEntrega;
import br.unitins.tp1.model.ItemCompra;
import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.model.StatusCompra;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.CompraRepository;
import br.unitins.tp1.repository.EnderecoClienteRepository;
import br.unitins.tp1.repository.MouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class CompraServiceImpl implements CompraService {

    @Inject
    CompraRepository repository;

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    EnderecoClienteRepository enderecoRepository;

    @Inject
    MouseRepository mouseRepository;

    // Qualquer exceção lançada aqui desfaz a transação inteira:
    // nem a compra é gravada nem o estoque é baixado
    @Override
    @Transactional
    public Compra criar(Long usuarioId, CompraDTO dto) {
        Cliente cliente = clienteRepository.findByUsuarioId(usuarioId);
        if (cliente == null) {
            throw new EntityNotFoundException("Cliente não encontrado");
        }

        // Mesmo erro para endereço inexistente e de outro cliente: não revela se o endereço existe
        EnderecoCliente endereco = enderecoRepository.findById(dto.enderecoId());
        if (endereco == null || !endereco.getCliente().getId().equals(cliente.getId())) {
            throw new EntityNotFoundException("Endereço de entrega não encontrado");
        }

        validarItensRepetidos(dto.itens());

        Compra compra = new Compra();
        compra.setCliente(cliente);
        compra.setData(LocalDateTime.now());
        compra.setEnderecoEntrega(EnderecoEntrega.copiarDe(endereco));
        compra.setStatus(StatusCompra.PENDENTE);

        // Ordem fixa de bloqueio (por id) evita deadlock entre compras simultâneas
        List<ItemCompraDTO> itensOrdenados = dto.itens().stream()
                .sorted(Comparator.comparing(ItemCompraDTO::mouseId))
                .toList();

        BigDecimal total = BigDecimal.ZERO;
        for (ItemCompraDTO itemDto : itensOrdenados) {
            // Bloqueia a linha do mouse até o fim da transação para não vender o mesmo estoque duas vezes
            Mouse mouse = mouseRepository.findById(itemDto.mouseId(), LockModeType.PESSIMISTIC_WRITE);
            // Mouse excluído (inativo) não pode mais ser vendido
            if (mouse == null || !Boolean.TRUE.equals(mouse.getAtivo())) {
                throw new EntityNotFoundException("Produto não encontrado");
            }
            if (mouse.getEstoque() < itemDto.quantidade()) {
                throw new ValidationException("estoque",
                        "Estoque insuficiente para o produto " + mouse.getModelo());
            }

            mouse.setEstoque(mouse.getEstoque() - itemDto.quantidade());

            ItemCompra item = new ItemCompra();
            item.setCompra(compra);
            item.setMouse(mouse);
            item.setQuantidade(itemDto.quantidade());
            item.setPrecoUnitario(mouse.getPreco());
            compra.getItens().add(item);

            total = total.add(item.getSubtotal());
        }

        compra.setTotal(total);
        repository.persist(compra);
        return compra;
    }

    @Override
    public List<Compra> listarPorUsuario(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    @Override
    public Compra buscarPorId(Long id, Long usuarioId) {
        return repository.findByIdAndUsuarioId(id, usuarioId);
    }

    private void validarItensRepetidos(List<ItemCompraDTO> itens) {
        Set<Long> mouseIds = new HashSet<>();
        for (ItemCompraDTO item : itens) {
            if (!mouseIds.add(item.mouseId())) {
                throw new ValidationException("itens", "O mesmo produto não pode aparecer mais de uma vez na compra");
            }
        }
    }
}
