package br.unitins.tp1.service;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.UsuarioCompletoDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import br.unitins.tp1.dto.UsuarioUpdateDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Usuario;

public interface UsuarioService {

    Usuario findByEmail(String email);

    Usuario autenticar(String email, String senha);

    Cliente cadastrarSimples(UsuarioSimplesDTO dto);

    Cliente cadastrarCompleto(UsuarioCompletoDTO dto);

    Cliente buscarPerfil(Long usuarioId);

    void atualizarDados(Long usuarioId, UsuarioUpdateDTO dto);

    void alterarSenha(Long usuarioId, AlterarSenhaDTO dto);

    void solicitarRecuperacaoSenha(String email);

    Long redefinirSenha(String token, String novaSenha);
}
