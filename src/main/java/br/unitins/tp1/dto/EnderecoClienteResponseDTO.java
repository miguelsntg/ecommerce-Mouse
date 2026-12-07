package br.unitins.tp1.dto;

import br.unitins.tp1.model.EnderecoCliente;

public record EnderecoClienteResponseDTO(
        Long id,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String estado
) {

    public static EnderecoClienteResponseDTO fromEntity(EnderecoCliente endereco) {
        return new EnderecoClienteResponseDTO(
                endereco.getId(),
                endereco.getCep(),
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCidade(),
                endereco.getEstado()
        );
    }
}
