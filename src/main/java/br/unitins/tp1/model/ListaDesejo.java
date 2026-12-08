package br.unitins.tp1.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.UniqueConstraint;

@Entity
public class ListaDesejo extends DefaultEntity {

    @OneToOne
    @JoinColumn(name = "cliente_id", nullable = false, unique = true)
    private Cliente cliente;

    // Set + restrição única na tabela de junção: o mesmo mouse não entra duas vezes
    @ManyToMany
    @JoinTable(
        name = "lista_desejo_mouse",
        joinColumns = @JoinColumn(name = "lista_desejo_id"),
        inverseJoinColumns = @JoinColumn(name = "mouse_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"lista_desejo_id", "mouse_id"})
    )
    private Set<Mouse> mouses = new HashSet<>();

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Set<Mouse> getMouses() {
        return mouses;
    }

    public void setMouses(Set<Mouse> mouses) {
        this.mouses = mouses;
    }
}
