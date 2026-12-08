package br.unitins.tp1.repository;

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
}
