package br.unitins.tp1.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.dto.UsuarioCompletoDTO;
import br.unitins.tp1.dto.UsuarioSimplesDTO;
import br.unitins.tp1.dto.UsuarioUpdateDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.EnderecoCliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.TokenRecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.TokenRecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Inject
    UsuarioRepository repository;

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    TokenRecuperacaoSenhaRepository tokenRepository;

    @Inject
    EnvioEmailService envioEmailService;

    @Override
    public Usuario findByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Override
    public Usuario autenticar(String email, String senha) {
        Usuario usuario = repository.findByEmail(email);
        if (usuario == null || senha == null || !BcryptUtil.matches(senha, usuario.getSenhaHash())) {
            return null;
        }
        return usuario;
    }

    @Override
    @Transactional
    public Cliente cadastrarSimples(UsuarioSimplesDTO dto) {
        Usuario usuario = criarUsuarioCliente(dto.email(), dto.senha());

        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome().trim());
        cliente.setUsuario(usuario);
        clienteRepository.persist(cliente);

        return cliente;
    }

    @Override
    @Transactional
    public Cliente cadastrarCompleto(UsuarioCompletoDTO dto) {
        String cpfNormalizado = validarENormalizarCpf(dto.cpf(), null);
        Usuario usuario = criarUsuarioCliente(dto.email(), dto.senha());

        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome().trim());
        cliente.setCpf(cpfNormalizado);
        cliente.setTelefone(dto.telefone().trim());
        cliente.setDataNascimento(dto.dataNascimento());
        cliente.setUsuario(usuario);

        EnderecoCliente endereco = toEnderecoEntity(dto.endereco(), cliente);
        cliente.getEnderecos().add(endereco);

        clienteRepository.persist(cliente);
        return cliente;
    }

    @Override
    public Cliente buscarPerfil(Long usuarioId) {
        Cliente cliente = clienteRepository.findByUsuarioId(usuarioId);
        if (cliente == null) {
            throw new EntityNotFoundException("Cliente não encontrado");
        }
        return cliente;
    }

    @Override
    @Transactional
    public void atualizarDados(Long usuarioId, UsuarioUpdateDTO dto) {
        Cliente cliente = buscarPerfil(usuarioId);
        cliente.setNome(dto.nome().trim());

        if (dto.cpf() != null && !dto.cpf().isBlank()) {
            cliente.setCpf(validarENormalizarCpf(dto.cpf(), cliente.getId()));
        }
        if (dto.telefone() != null) {
            cliente.setTelefone(dto.telefone().isBlank() ? null : dto.telefone().trim());
        }
        if (dto.dataNascimento() != null) {
            cliente.setDataNascimento(dto.dataNascimento());
        }
    }

    @Override
    @Transactional
    public void alterarSenha(Long usuarioId, AlterarSenhaDTO dto) {
        Usuario usuario = repository.findById(usuarioId);
        if (usuario == null) {
            throw new EntityNotFoundException("Usuário não encontrado");
        }
        if (!BcryptUtil.matches(dto.senhaAtual(), usuario.getSenhaHash())) {
            throw new ValidationException("senhaAtual", "Senha atual incorreta");
        }
        usuario.setSenhaHash(BcryptUtil.bcryptHash(dto.novaSenha()));
    }

    @Override
    @Transactional
    public void solicitarRecuperacaoSenha(String email) {
        Usuario usuario = repository.findByEmail(email);
        if (usuario == null) {
            return;
        }

        String token = gerarTokenAleatorio();
        TokenRecuperacaoSenha registro = new TokenRecuperacaoSenha();
        registro.setToken(token);
        registro.setUsuario(usuario);
        registro.setExpiracao(LocalDateTime.now().plusMinutes(30));
        registro.setUsado(false);
        tokenRepository.persist(registro);

        envioEmailService.enviarRecuperacaoSenha(usuario.getEmail(), token);
    }

    @Override
    @Transactional
    public Long redefinirSenha(String token, String novaSenha) {
        TokenRecuperacaoSenha registro = tokenRepository.findByToken(token);
        if (registro == null || registro.isUsado() || registro.getExpiracao().isBefore(LocalDateTime.now())) {
            throw new ValidationException("token", "Token de recuperação inválido ou expirado");
        }

        Usuario usuario = registro.getUsuario();
        usuario.setSenhaHash(BcryptUtil.bcryptHash(novaSenha));
        registro.setUsado(true);
        return usuario.getId();
    }

    private String gerarTokenAleatorio() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private Usuario criarUsuarioCliente(String email, String senha) {
        String emailNormalizado = email.trim().toLowerCase();
        if (repository.findByEmail(emailNormalizado) != null) {
            throw new ValidationException("email", "E-mail já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(emailNormalizado);
        usuario.setSenhaHash(BcryptUtil.bcryptHash(senha));
        usuario.setPerfil(Perfil.CLIENTE);
        repository.persist(usuario);
        return usuario;
    }

    private String validarENormalizarCpf(String cpf, Long clienteIdAtual) {
        String digitos = cpf == null ? "" : cpf.replaceAll("\\D", "");
        if (!isCpfValido(digitos)) {
            throw new ValidationException("cpf", "CPF inválido");
        }

        Cliente existente = clienteRepository.findByCpf(digitos);
        if (existente != null && !existente.getId().equals(clienteIdAtual)) {
            throw new ValidationException("cpf", "CPF já cadastrado");
        }
        return digitos;
    }

    private boolean isCpfValido(String cpf) {
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        int d1 = calcularDigitoCpf(cpf, 9);
        int d2 = calcularDigitoCpf(cpf, 10);
        return (cpf.charAt(9) - '0') == d1 && (cpf.charAt(10) - '0') == d2;
    }

    private int calcularDigitoCpf(String cpf, int tamanho) {
        int soma = 0;
        int peso = tamanho + 1;
        for (int i = 0; i < tamanho; i++) {
            soma += (cpf.charAt(i) - '0') * (peso - i);
        }
        int resto = 11 - (soma % 11);
        return resto >= 10 ? 0 : resto;
    }

    private EnderecoCliente toEnderecoEntity(EnderecoClienteDTO dto, Cliente cliente) {
        EnderecoCliente endereco = new EnderecoCliente();
        endereco.setCep(dto.cep());
        endereco.setLogradouro(dto.logradouro().trim());
        endereco.setNumero(dto.numero().trim());
        endereco.setComplemento(dto.complemento() == null || dto.complemento().isBlank() ? null : dto.complemento().trim());
        endereco.setBairro(dto.bairro().trim());
        endereco.setCidade(dto.cidade().trim());
        endereco.setEstado(dto.estado().trim().toUpperCase());
        endereco.setCliente(cliente);
        return endereco;
    }
}
