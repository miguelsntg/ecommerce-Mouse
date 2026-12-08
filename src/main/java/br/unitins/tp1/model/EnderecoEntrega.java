package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

// Cópia do endereço escolhido no momento da compra: alterações ou exclusões
// posteriores no endereço do cliente não afetam o histórico da compra
@Embeddable
public class EnderecoEntrega {

    @Column(name = "entrega_cep", nullable = false, length = 8)
    private String cep;

    @Column(name = "entrega_logradouro", nullable = false, length = 120)
    private String logradouro;

    @Column(name = "entrega_numero", nullable = false, length = 20)
    private String numero;

    @Column(name = "entrega_complemento", length = 60)
    private String complemento;

    @Column(name = "entrega_bairro", nullable = false, length = 60)
    private String bairro;

    @Column(name = "entrega_cidade", nullable = false, length = 60)
    private String cidade;

    @Column(name = "entrega_estado", nullable = false, length = 2)
    private String estado;

    public static EnderecoEntrega copiarDe(EnderecoCliente endereco) {
        EnderecoEntrega entrega = new EnderecoEntrega();
        entrega.setCep(endereco.getCep());
        entrega.setLogradouro(endereco.getLogradouro());
        entrega.setNumero(endereco.getNumero());
        entrega.setComplemento(endereco.getComplemento());
        entrega.setBairro(endereco.getBairro());
        entrega.setCidade(endereco.getCidade());
        entrega.setEstado(endereco.getEstado());
        return entrega;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
