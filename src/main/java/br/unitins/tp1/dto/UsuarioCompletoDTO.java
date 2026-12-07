package br.unitins.tp1.dto;

import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record UsuarioCompletoDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(max = 100, message = "O nome deve conter no máximo 100 caracteres")
        String nome,
        @NotBlank(message = "O e-mail deve ser informado")
        @Email(message = "E-mail inválido")
        String email,
        @NotBlank(message = "A senha deve ser informada")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String senha,
        @NotBlank(message = "O CPF deve ser informado")
        String cpf,
        @NotBlank(message = "O telefone deve ser informado")
        @Size(max = 20, message = "O telefone deve conter no máximo 20 caracteres")
        String telefone,
        @NotNull(message = "A data de nascimento deve ser informada")
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dataNascimento,
        @NotNull(message = "O endereço deve ser informado")
        @Valid
        EnderecoClienteDTO endereco
) {
}
