package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioSimplesDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(max = 100, message = "O nome deve conter no máximo 100 caracteres")
        String nome,
        @NotBlank(message = "O e-mail deve ser informado")
        @Email(message = "E-mail inválido")
        String email,
        @NotBlank(message = "A senha deve ser informada")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String senha
) {
}
