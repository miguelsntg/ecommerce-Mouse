package br.unitins.tp1.dto;

import java.time.LocalDate;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;

public record UsuarioPerfilResponseDTO(
        Long id,
        String email,
        Perfil perfil,
        String nome,
        String cpf,
        String telefone,
        LocalDate dataNascimento
) {

    public static UsuarioPerfilResponseDTO fromEntity(Cliente cliente) {
        return new UsuarioPerfilResponseDTO(
                cliente.getUsuario().getId(),
                cliente.getUsuario().getEmail(),
                cliente.getUsuario().getPerfil(),
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getTelefone(),
                cliente.getDataNascimento()
        );
    }
}
