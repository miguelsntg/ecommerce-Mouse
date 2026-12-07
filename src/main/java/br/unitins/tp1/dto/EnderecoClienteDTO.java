package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoClienteDTO(
        @NotBlank(message = "O CEP deve ser informado")
        @Pattern(regexp = "\\d{8}", message = "O CEP deve conter 8 dígitos numéricos")
        String cep,
        @NotBlank(message = "O logradouro deve ser informado")
        @Size(max = 120, message = "O logradouro deve conter no máximo 120 caracteres")
        String logradouro,
        @NotBlank(message = "O número deve ser informado")
        @Size(max = 20, message = "O número deve conter no máximo 20 caracteres")
        String numero,
        @Size(max = 60, message = "O complemento deve conter no máximo 60 caracteres")
        String complemento,
        @NotBlank(message = "O bairro deve ser informado")
        @Size(max = 60, message = "O bairro deve conter no máximo 60 caracteres")
        String bairro,
        @NotBlank(message = "A cidade deve ser informada")
        @Size(max = 60, message = "A cidade deve conter no máximo 60 caracteres")
        String cidade,
        @NotBlank(message = "O estado deve ser informado")
        @Size(min = 2, max = 2, message = "O estado deve conter a sigla com 2 caracteres")
        String estado
) {
}
