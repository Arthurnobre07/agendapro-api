# AgendaPro

Plataforma web de agendamento de serviços para múltiplos estabelecimentos. O sistema permite que proprietários gerenciem seus estabelecimentos, profissionais ofereçam serviços e clientes realizem agendamentos.

## Tecnologias utilizadas

### Back-end
- Java 21
- Spring Boot 3
- Spring Data JPA
- Spring Security
- JWT para autenticação
- PostgreSQL
- Maven
- OpenAPI / Swagger

### Front-end
- React
- TypeScript
- Vite

### Infraestrutura
- Docker Compose
- PostgreSQL 16

## Estrutura do projeto

- `backend/`: API REST desenvolvida com Java e Spring Boot.
- `frontend/`: aplicação web desenvolvida com React e TypeScript.
- `docs/`: documentação técnica, modelagem e contrato da API.
- `compose.yml`: configuração do banco PostgreSQL para desenvolvimento local.

## Funcionalidades

### Autenticação e usuários
- Cadastro de usuários.
- Cadastro de proprietários.
- Login com autenticação JWT.
- Controle de papéis de usuário.
- Consulta e atualização do próprio perfil.

### Estabelecimentos
- Cadastro e gerenciamento de estabelecimentos.
- Associação de estabelecimentos ao proprietário responsável.
- Consulta pública de estabelecimentos.
- Listagem dos estabelecimentos do proprietário autenticado.

### Profissionais e vínculos
- Criação de perfil profissional.
- Convites enviados por estabelecimentos.
- Solicitações de vínculo feitas por profissionais.
- Aceitação, recusa, aprovação e encerramento de vínculos.
- Consulta de profissionais vinculados a estabelecimentos.

### Serviços e agenda
- Cadastro de categorias e serviços.
- Associação de serviços a profissionais.
- Personalização de preço e duração por profissional.
- Cadastro de disponibilidades semanais.
- Cadastro de bloqueios de horário.
- Consulta de horários livres.

### Agendamentos e avaliações
- Criação e gerenciamento de agendamentos.
- Confirmação, cancelamento, conclusão e reagendamento.
- Consulta de agendamentos por cliente, profissional e estabelecimento.
- Avaliação de atendimentos concluídos.

## Requisitos

- Java 21
- Maven 3.9 ou superior
- Node.js 20 ou superior
- npm
- Docker Desktop

## Configuração do ambiente

### 1. Variáveis de ambiente

Na raiz do projeto, crie um arquivo `.env` com as variáveis necessárias:

```env
DB_PASSWORD=sua_senha_local
JWT_SECRET=uma_chave_secreta_forte
```

Não publique esse arquivo no GitHub.

O Compose utiliza `DB_PASSWORD` para configurar o PostgreSQL. O backend utiliza também `JWT_SECRET` para assinar os tokens JWT.

### 2. Banco de dados

Na raiz do projeto, execute:

```bash
docker compose up -d
```

Configuração local:

| Parâmetro | Valor |
|---|---|
| Banco | agendapro |
| Usuário | agendapro |
| Porta no computador | 5433 |
| Porta no container | 5432 |
| Container | agendapro-postgres |

A senha é definida pela variável `DB_PASSWORD`.

### 3. Back-end

Entre na pasta:

```bash
cd backend
```

Execute a aplicação:

```bash
mvn spring-boot:run
```

A API ficará disponível em:

`http://localhost:8080`

Documentação Swagger:

`http://localhost:8080/swagger-ui.html`

Health check:

`http://localhost:8080/actuator/health`

O backend utiliza as variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET`. Quando não informadas, existem valores padrão para URL e usuário do banco; senha e segredo JWT precisam ser configurados.

### 4. Front-end

Em outro terminal:

```bash
cd frontend
npm install
```

Configure o arquivo `.env` do frontend com:

```env
VITE_API_URL=http://localhost:8080/api
```

Execute:

```bash
npm run dev
```

A aplicação ficará disponível em:

`http://localhost:5173`

## Documentação adicional

- `docs/API_CONTRATO_INICIAL.md`: endpoints e contrato da API.
- `docs/MODELAGEM.md`: entidades, relacionamentos e regras de negócio.
- `docs/PLANO_DE_IMPLEMENTACAO.md`: checklist de implementação e validação.

## Observações

O projeto utiliza PostgreSQL e Hibernate com `ddl-auto: update` no ambiente atualmente configurado. Essa configuração atualiza o esquema do banco durante a execução, mas não substitui uma estratégia formal de migrações para ambientes de produção.

As credenciais e os dados utilizados no desenvolvimento devem ser fictícios. Não publique senhas, tokens, chaves JWT ou dados pessoais reais.