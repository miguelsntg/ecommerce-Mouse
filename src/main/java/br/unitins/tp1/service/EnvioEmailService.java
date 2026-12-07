package br.unitins.tp1.service;

public interface EnvioEmailService {

    void enviarRecuperacaoSenha(String destinatario, String token);
}
