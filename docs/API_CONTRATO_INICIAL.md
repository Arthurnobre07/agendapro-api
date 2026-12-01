# Contrato da API — AgendaPro

## 1. Informações gerais

A API do AgendaPro utiliza arquitetura REST e possui o prefixo:

`/api`

Tecnologias:
- Java 21
- Spring Boot
- Spring Security
- JWT
- Spring Data JPA
- PostgreSQL

A autenticação é realizada por token JWT enviado no cabeçalho:

`Authorization: Bearer {token}`

Os endpoints não listados como públicos exigem autenticação.

A autorização específica de proprietário, profissional ou cliente também depende das regras de negócio e validações do servidor.

## 2. Autenticação e usuários

### Autenticação

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Realiza login e retorna os dados de autenticação e JWT |

### Usuários

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/usuarios` | Público | Cadastra usuário |
| POST | `/api/usuarios/proprietarios` | Público | Cadastra proprietário |

### Perfil autenticado

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| GET | `/api/auth/me` | Autenticado | Consulta o próprio perfil |
| PATCH | `/api/auth/me` | Autenticado | Atualiza o próprio perfil |

## 3. Estabelecimentos

### Operações do proprietário

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| GET | `/api/estabelecimentos` | Autenticado | Lista estabelecimentos do proprietário autenticado |
| GET | `/api/estabelecimentos/{id}` | Autenticado | Consulta estabelecimento dentro do escopo do proprietário |
| POST | `/api/estabelecimentos` | Autenticado | Cadastra estabelecimento |
| PUT | `/api/estabelecimentos/{id}` | Autenticado | Atualiza estabelecimento |
| DELETE | `/api/estabelecimentos/{id}` | Autenticado | Desativa estabelecimento |

A listagem do proprietário utiliza paginação. O controlador obtém a identidade do proprietário a partir do usuário autenticado.

### Consultas públicas

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| GET | `/api/public/estabelecimentos` | Público | Lista estabelecimentos ativos |
| GET | `/api/public/estabelecimentos/{id}` | Público | Consulta detalhes de estabelecimento ativo |

Parâmetros de listagem pública:
- `nome`: filtro pelo nome.
- `page`: página.
- `size`: quantidade de resultados.
- `sort`: ordenação.

## 4. Profissionais

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/profissionais/me` | Autenticado | Cria perfil profissional do usuário atual |
| GET | `/api/profissionais/me` | Autenticado | Consulta próprio perfil profissional |
| PUT | `/api/profissionais/me` | Autenticado | Atualiza próprio perfil profissional |
| GET | `/api/profissionais/{id}` | Autenticado | Consulta profissional por identificador |
| GET | `/api/profissionais/me/convites` | Autenticado | Lista convites do profissional |
| GET | `/api/profissionais/me/vinculos` | Autenticado | Lista vínculos ativos do profissional |

## 5. Vínculos profissionais

### Operações de vínculo

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/estabelecimentos/{id}/convites` | Autenticado | Envia convite a profissional |
| POST | `/api/estabelecimentos/{id}/solicitacoes` | Autenticado | Solicita vínculo com estabelecimento |
| GET | `/api/estabelecimentos/{id}/solicitacoes` | Autenticado | Lista solicitações recebidas |
| GET | `/api/estabelecimentos/{id}/profissionais` | Público | Lista profissionais com vínculo ativo |
| PATCH | `/api/vinculos/{id}/aceitar` | Autenticado | Aceita convite |
| PATCH | `/api/vinculos/{id}/recusar` | Autenticado | Recusa convite |
| PATCH | `/api/vinculos/{id}/aprovar` | Autenticado | Aprova solicitação |
| PATCH | `/api/vinculos/{id}/recusar-solicitacao` | Autenticado | Recusa solicitação |
| PATCH | `/api/vinculos/{id}/encerrar` | Autenticado | Encerra vínculo |

## 6. Categorias e serviços

### Categorias

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/estabelecimentos/{id}/categorias` | Autenticado | Cria categoria |
| GET | `/api/estabelecimentos/{id}/categorias` | Público | Lista categorias do estabelecimento |
| PUT | `/api/categorias/{id}` | Autenticado | Atualiza categoria |
| DELETE | `/api/categorias/{id}` | Autenticado | Desativa categoria |

### Serviços

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/estabelecimentos/{id}/servicos` | Autenticado | Cria serviço |
| GET | `/api/estabelecimentos/{id}/servicos` | Público | Lista serviços do estabelecimento |
| GET | `/api/servicos/{id}` | Público | Consulta serviço |
| PUT | `/api/servicos/{id}` | Autenticado | Atualiza serviço |
| DELETE | `/api/servicos/{id}` | Autenticado | Desativa serviço |

Parâmetro opcional:
- `categoriaId`: filtra serviços por categoria.

### Serviços oferecidos por profissionais

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/vinculos/{id}/servicos` | Autenticado | Associa serviço ao vínculo |
| GET | `/api/vinculos/{id}/servicos` | Autenticado | Lista serviços associados ao vínculo |
| PATCH | `/api/profissional-servicos/{id}` | Autenticado | Atualiza oferta do profissional |
| GET | `/api/servicos/{id}/profissionais` | Público | Lista profissionais que oferecem o serviço |

## 7. Disponibilidade

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/vinculos/{id}/disponibilidades` | Autenticado | Cria disponibilidade |
| GET | `/api/vinculos/{id}/disponibilidades` | Autenticado | Lista disponibilidades |
| PUT | `/api/disponibilidades/{id}` | Autenticado | Atualiza disponibilidade |
| DELETE | `/api/disponibilidades/{id}` | Autenticado | Remove disponibilidade |
| GET | `/api/profissional-servicos/{id}/horarios-livres` | Público | Consulta horários livres para uma oferta |

Parâmetro:
- `data`: data da consulta no formato `YYYY-MM-DD`.

## 8. Bloqueios de horário

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/vinculos/{id}/bloqueios` | Autenticado | Cria bloqueio de horário |
| PUT | `/api/bloqueios/{id}` | Autenticado | Atualiza bloqueio |
| DELETE | `/api/bloqueios/{id}` | Autenticado | Remove bloqueio |

## 9. Agendamentos

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/agendamentos` | Autenticado | Cria agendamento |
| GET | `/api/agendamentos/me` | Autenticado | Lista agendamentos do cliente autenticado |
| GET | `/api/profissionais/me/agendamentos` | Autenticado | Lista agenda do profissional autenticado |
| GET | `/api/estabelecimentos/{id}/agendamentos` | Autenticado | Lista agendamentos do estabelecimento |
| GET | `/api/estabelecimentos/{id}/clientes` | Autenticado | Lista clientes do estabelecimento |
| GET | `/api/agendamentos/{id}` | Autenticado | Consulta detalhes do agendamento |
| GET | `/api/agendamentos/{id}/horarios-livres` | Autenticado | Consulta horários para reagendamento |
| PATCH | `/api/agendamentos/{id}/confirmar` | Autenticado | Confirma agendamento |
| PATCH | `/api/agendamentos/{id}/cancelar` | Autenticado | Cancela agendamento |
| PATCH | `/api/agendamentos/{id}/concluir` | Autenticado | Conclui atendimento |
| PATCH | `/api/agendamentos/{id}/reagendar` | Autenticado | Reagenda atendimento |

Parâmetros de listagem:
- `status`: situação do agendamento.
- `inicio`: início do período.
- `fim`: fim do período.
- `page`: página.
- `size`: quantidade de resultados.
- `sort`: ordenação.

Parâmetro para consulta de horários:
- `data`: data no formato `YYYY-MM-DD`.

Exemplo de corpo para criação:

```json
{
  "profissionalServicoId": 1,
  "inicio": "2030-01-07T09:00:00",
  "observacao": null
}
```

Exemplo de corpo para reagendamento:

```json
{
  "inicio": "2030-01-07T10:00:00"
}
```

Exemplo de corpo para cancelamento:

```json
{
  "motivo": "Imprevisto pessoal"
}
```

Status possíveis:
- PENDENTE
- CONFIRMADO
- CONCLUIDO
- CANCELADO

## 10. Avaliações

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/agendamentos/{id}/avaliacoes` | Autenticado | Avalia atendimento concluído |
| GET | `/api/estabelecimentos/{id}/avaliacoes` | Público | Lista avaliações do estabelecimento |

Exemplo de corpo:

```json
{
  "nota": 5,
  "comentario": "Excelente atendimento!"
}
```

A nota deve estar entre 1 e 5. Cada agendamento pode receber uma única avaliação e precisa estar concluído.

## 11. Respostas HTTP

| Código | Significado |
|---|---|
| 200 | Operação realizada com sucesso |
| 201 | Recurso criado |
| 204 | Operação concluída sem conteúdo de resposta |
| 400 | Dados inválidos ou regra de negócio violada |
| 401 | Usuário não autenticado ou token inválido |
| 403 | Usuário autenticado sem autorização |
| 404 | Recurso não encontrado ou fora do escopo acessível |
| 409 | Conflito de estado ou recurso |

Os códigos efetivamente retornados podem variar conforme o tratamento de exceções e as regras de cada operação.

## 12. Observações

- Os endpoints públicos são definidos na configuração de segurança da aplicação.
- Os demais endpoints exigem autenticação.
- A autenticação não substitui a validação de propriedade e vínculo no servidor.
- A API utiliza paginação e ordenação em consultas que retornam listas paginadas.
- Os exemplos de requisição são ilustrativos; os DTOs e validações do backend definem o contrato efetivo de cada operação.

Relatórios de atendimentos e receita não estão incluídos neste contrato, pois não foram identificados controladores correspondentes na implementação analisada.