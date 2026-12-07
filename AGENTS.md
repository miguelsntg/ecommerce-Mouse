# Regras do projeto ecommerce-Mouse (Web Service REST)

## Stack (não troque)
- Quarkus 3.38.x, Java 25, Maven (`./mvnw`), PostgreSQL, Hibernate ORM com Panache (padrão **Repository**).
- Pacote base: `br.unitins.tp1`, com as camadas `model`, `dto`, `repository`, `service`, `resource`, `exception`.
- **Não use Spring.** Segurança com `quarkus-smallrye-jwt` + `quarkus-smallrye-jwt-build`; extra com `quarkus-oidc` (Keycloak).

## Convenções que já existem (siga o mesmo estilo)
- Entidades herdam de `DefaultEntity` (id Long, IDENTITY).
- Service = interface `XService` + `XServiceImpl` (`@ApplicationScoped`, `@Transactional` nas escritas).
- Resource usa `Response`, retorna 404 quando `findById` é null, 201 no POST, 204 no PUT/DELETE.
- DTOs são `record`s: `XDTO` (entrada, com Bean Validation e mensagens em português) e `XResponseDTO` (saída, com `fromEntity`).
- Erros usam `ValidationException(campo, mensagem)` e `EntityNotFoundException`, já tratados pelos mappers em `exception/`.
- Testes: `@QuarkusTest` + RestAssured, um `XResourceTest` por resource, apoiado em dados do `import.sql`.
- Código, nomes de classes e mensagens em português, como no restante do projeto.

## DTOs (exigência do professor)
- Cada funcionalidade de e-commerce (login, cadastro, edição de dados, alteração e recuperação de senha, vitrine, lista de desejos, endereços do cliente, compra, histórico) tem **DTOs próprios**, com apenas os campos necessários para aquela funcionalidade.
- **Nunca** devolva entidade JPA e **nunca** reutilize os DTOs dos CRUDs administrativos (`MouseDTO`, `MouseResponseDTO`, `MarcaDTO`, `MarcaResponseDTO` etc.) nessas funcionalidades.
- Nomes sugeridos: `LoginDTO`, `TokenResponseDTO`, `UsuarioSimplesDTO`, `UsuarioCompletoDTO`, `UsuarioUpdateDTO`, `AlterarSenhaDTO`, `EsqueciSenhaDTO`, `RedefinirSenhaDTO`, `MouseResumoDTO`, `MouseDetalheDTO`, `EnderecoClienteDTO`, `CompraDTO`, `CompraResumoDTO`, `CompraDetalheDTO`.

## Regras de segurança (obrigatórias)
1. Nunca exponha entidade JPA no JSON. Sempre DTO.
2. Senha somente com BCrypt (`io.quarkus.elytron.security.common.BcryptUtil`). Nunca em texto puro, nunca em response, nunca em log.
3. Funcionalidades com JWT identificam o usuário **sempre pelo token** (`JsonWebToken`), nunca por `id` na URL ou no body, e só dão acesso aos **dados do próprio usuário**. Vale para lista de desejos, endereços, compra, histórico, edição de dados e troca de senha.
4. Perfis: `ADMIN` e `CLIENTE` (enum `Perfil`), colocados no claim `groups` do JWT.
5. Públicos (sem token): login, cadastro de usuário, "esqueci minha senha", redefinir senha, busca de produtos e busca de produto por ID (vitrine).
6. Escrita nos CRUDs administrativos (POST/PUT/DELETE de Mouse, Marca, Fornecedor, Sensor etc.): somente `@RolesAllowed("ADMIN")`.
7. Endpoints do cliente (lista de desejos, endereços, compra, histórico, editar dados, alterar senha): `@RolesAllowed("CLIENTE")`.
8. Recuperação de senha: não revelar se o e-mail existe; token aleatório, expira em 30 min e só pode ser usado uma vez. **O token nunca aparece em log.**
9. Chaves JWT em `src/main/resources` (par PEM de desenvolvimento) e configuradas em `application.properties`. Nada de segredo hardcoded em classe Java.

## Logs na camada Resource (exigência do professor)
- **Todo Resource** (os existentes e os novos) tem um logger: `private static final Logger LOG = Logger.getLogger(XResource.class);` com `org.jboss.logging.Logger`. Use `LOG.infof(...)`/`LOG.warnf(...)` com placeholders, sem concatenar texto.
- Níveis:
  - `DEBUG`: entrada em um endpoint e detalhes úteis para depuração (ids, filtros de busca, paginação).
  - `INFO`: operação relevante concluída (login realizado, usuário cadastrado, compra criada, senha alterada, recurso criado/alterado/removido).
  - `WARN`: falha esperada de negócio (login inválido, recurso não encontrado, acesso a dado de outro usuário, estoque insuficiente, token de recuperação inválido).
  - `ERROR`: exceção inesperada, sempre com a exceção (`LOG.error("mensagem", e)`).
- **Nunca registre informação sensível:** senha (atual ou nova), hash de senha, JWT, token de recuperação de senha, CPF, telefone, endereço completo, nem o corpo inteiro da requisição. Para identificar o usuário, use o **id** (do token), não e-mail nem nome.
- Exemplos corretos: `LOG.infof("Compra criada: compraId=%d, usuarioId=%d, itens=%d", ...)`, `LOG.warnf("Falha de login")`.
- Configuração: `%dev` com nível DEBUG para `br.unitins.tp1`; padrão INFO. Não habilite log de SQL com parâmetros nem access log com o header `Authorization`.
- Não registre logs dentro de laços.

## Regras de trabalho
- Antes de escrever código, gere o **Implementation Plan** e espere minha aprovação.
- Trabalhe **um bloco por vez**. Ao final de cada bloco: `./mvnw test` verde, e um teste novo por endpoint criado (caminho feliz + 401/403 + 404 quando fizer sentido).
- Não reescreva arquivos que não fazem parte do bloco. Não renomeie pacotes nem mude a stack.
- Não apague nem altere os testes existentes para fazê-los passar.
- Dados de teste novos vão no `import.sql` (usuários de teste: um ADMIN e um CLIENTE, senha em hash BCrypt).
- Ao terminar, liste os arquivos criados/alterados e como testar cada endpoint com `curl`.
