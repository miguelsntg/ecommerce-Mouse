package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Compra;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CompraRepository implements PanacheRepository<Compra> {

    // Histórico do cliente: mais recentes primeiro
    public List<Compra> findByUsuarioId(Long usuarioId) {
        return find("cliente.usuario.id = ?1",
                Sort.descending("data").and("id", Sort.Direction.Descending),
                usuarioId).list();
    }

    // Retorna null quando a compra não existe ou pertence a outro cliente
    public Compra findByIdAndUsuarioId(Long id, Long usuarioId) {
        return find("id = ?1 and cliente.usuario.id = ?2", id, usuarioId).firstResult();
    }
}
