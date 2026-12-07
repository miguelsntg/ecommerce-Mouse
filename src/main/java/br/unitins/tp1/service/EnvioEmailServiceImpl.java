package br.unitins.tp1.service;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class EnvioEmailServiceImpl implements EnvioEmailService {

    @Inject
    Mailer mailer;

    @Override
    public void enviarRecuperacaoSenha(String destinatario, String token) {
        String assunto = "Recuperação de senha - E-commerce Mouse";
        String corpo = "Você solicitou a redefinição de sua senha.\n\n"
                + "Token de recuperação (válido por 30 minutos):\n"
                + token + "\n\n"
                + "Se você não solicitou esta alteração, ignore este e-mail.";
        mailer.send(Mail.withText(destinatario, assunto, corpo));
    }
}
