package br.unitins.tp1.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(max = 100, message = "O nome deve conter no máximo 100 caracteres")
        String nome,
        String cpf,
        @Size(max = 20, message = "O telefone deve conter no máximo 20 caracteres")
        String telefone,
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dataNascimento
) {
}
