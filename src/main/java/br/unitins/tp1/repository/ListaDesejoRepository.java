package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.ListaDesejo;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ListaDesejoRepository implements PanacheRepository<ListaDesejo> {

    public ListaDesejo findByUsuarioId(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        return find("cliente.usuario.id = ?1", usuarioId).firstResult();
    }

    // Listas de desejos (de qualquer cliente) que contêm o mouse informado
    public List<ListaDesejo> findByMouseId(Long mouseId) {
        return find("select l from ListaDesejo l join l.mouses m where m.id = ?1", mouseId).list();
    }
}
