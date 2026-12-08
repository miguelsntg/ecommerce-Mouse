package br.unitins.tp1.exception;

// Operação recusada pelo estado atual do recurso (ex.: excluir registro que está em uso): HTTP 409
public class ConflitoException extends RuntimeException {

    public ConflitoException(String message) {
        super(message);
    }

    // Verifica se a falha do banco foi uma violação de integridade (ex.: chave estrangeira)
    public static boolean causadaPorViolacaoDeIntegridade(Throwable erro) {
        Throwable atual = erro;
        while (atual != null) {
            if (atual instanceof org.hibernate.exception.ConstraintViolationException) {
                return true;
            }
            atual = atual.getCause();
        }
        return false;
    }
}
