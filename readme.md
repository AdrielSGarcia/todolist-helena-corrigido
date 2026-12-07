## Questões

### 1. Qual é a diferença entre autenticação e autorização? Exemplifique com o projeto.

Autenticação em um sistema é o ato de um usuário inserir suas credenciais, algo que só ele saiba, de modo que comprove que ele é realmente quem diz ser. Autorização é quando esse usuário tem acesso ou não a determinadas páginas em um sistema. Um exemplo disso é a diferenciação do acesso entre um usuário comum e um administrador, em que esse último possui autorização para acessar mais coisas que o primeiro.

### 2. Para que servem `SecurityFilterChain`, `UserDetailsService` e `PasswordEncoder`?

- SecurityFilterChain é o modo como o Spring Security define a política de autorização dos endpoints; 
- UserDetailsService retorna um objeto UserDetails, que contém as informações do usuário. Juntas, elas fornecem uma maneira de obter e validar o usuário;
- PasswordEncoder é a função de criptografar a senha do usuário, fornecendo maior segurança.

### 3. Qual é a diferença entre os códigos HTTP 401 e 403?

401 ocorre quando o usuário não está autenticado ou informou credenciais inválidas. 403 ocorre quando o usuário está autenticado (logado), mas não tem permissão de acesso.

### 4. Como as regras de acesso foram configuradas?

As regras de acesso foram configuradas na classe `SecurityConfig`, dentro do bean `SecurityFilterChain`, utilizando `authorizeHttpRequests` e `requestMatchers` por método HTTP e rota: `POST /tarefas/cadastrar`, `GET /tarefas/listar` e `GET /tarefas/buscarPorId/{id}` exigem perfil `USER` ou `ADMIN`; `DELETE /tarefas/excluir/{id}` exige perfil `ADMIN`; e qualquer outra rota é bloqueada com `anyRequest().denyAll()`.

### 5. O que é CSRF e como foi tratado no projeto?

CSRF (Cross-Site Request Forgery) é um ataque em que um site malicioso induz o navegador de um usuário autenticado a enviar requisições indesejadas aproveitando cookies de sessão. Como esta aplicação é uma API REST stateless autenticada via cabeçalho `Authorization` (HTTP Basic) e não via cookies de sessão, a proteção CSRF foi desabilitada (`csrf.disable()`) junto com `SessionCreationPolicy.STATELESS` para evitar bloqueios `403 Forbidden` em requisições `POST` e `DELETE` feitas por clientes de API (como Thunder Client ou Postman).

## Usuários para teste

| Papel | Login | Senha |
|---|---|---|
| ADMIN | `Ademir` | `adm1234` |
| USER | `Ursula` | `usr1234` |

