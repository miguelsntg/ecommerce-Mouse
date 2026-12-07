package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
        @NotBlank(message = "O e-mail deve ser informado")
        @Email(message = "E-mail inválido")
        String email,
        @NotBlank(message = "A senha deve ser informada")
        String senha
) {
}
