package br.unitins.tp1.repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.model.TipoMouse;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MouseRepository implements PanacheRepository<Mouse> {

    public List<Mouse> findByMarca(String marca) {
        return find("upper(marca.nome) LIKE upper(?1)", "%" + marca + "%").list();
    }

    public List<Mouse> findByModelo(String modelo) {
        return find("upper(modelo) LIKE upper(?1)", "%" + modelo + "%").list();
    }

    // Busca da vitrine: cada filtro só entra na consulta quando informado (null = ignorado)
    public PanacheQuery<Mouse> buscarVitrine(String nome, String marca, TipoMouse tipo,
            BigDecimal precoMin, BigDecimal precoMax) {
        StringBuilder jpql = new StringBuilder("from Mouse m where 1 = 1");
        Map<String, Object> params = new HashMap<>();

        if (nome != null) {
            jpql.append(" and upper(m.modelo) like upper(:nome)");
            params.put("nome", "%" + nome + "%");
        }
        if (marca != null) {
            jpql.append(" and upper(m.marca.nome) like upper(:marca)");
            params.put("marca", "%" + marca + "%");
        }
        if (tipo != null) {
            // nome da entidade vem de um enum fechado, nunca do texto do usuário
            jpql.append(" and type(m) = ").append(switch (tipo) {
                case PADRAO -> "MousePadrao";
                case GAMER -> "MouseGamer";
                case ERGONOMICO -> "MouseErgonomico";
            });
        }
        if (precoMin != null) {
            jpql.append(" and m.preco >= :precoMin");
            params.put("precoMin", precoMin);
        }
        if (precoMax != null) {
            jpql.append(" and m.preco <= :precoMax");
            params.put("precoMax", precoMax);
        }

        return find(jpql.toString(), Sort.by("modelo").and("id"), params);
    }

}
