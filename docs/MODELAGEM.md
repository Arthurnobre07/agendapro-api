# Modelagem do AgendaPro

## 1. Visão geral

O AgendaPro é uma plataforma de agendamento que permite o gerenciamento de múltiplos estabelecimentos, profissionais, serviços e atendimentos.

A modelagem utiliza usuários com diferentes papéis e relacionamentos que permitem que um mesmo proprietário administre vários estabelecimentos.

## 2. Entidades

### Usuario

Representa uma pessoa cadastrada no sistema.

Principais atributos:
- id
- nome
- email
- senha
- telefone
- papeis
- ativo
- criadoEm

Um usuário pode possuir mais de um papel:

- CLIENTE
- PROFISSIONAL
- PROPRIETARIO
- ADMINISTRADOR

Os papéis são armazenados em uma coleção associada ao usuário.

### Estabelecimento

Representa um negócio cadastrado na plataforma.

Principais atributos:
- id
- nome
- descricao
- telefone
- endereco
- ativo
- criadoEm
- proprietario

Cada estabelecimento pertence obrigatoriamente a um usuário proprietário.

Um mesmo proprietário pode administrar vários estabelecimentos.

### Profissional

Representa o perfil profissional de um usuário.

Principais atributos:
- id
- usuario
- bio
- especialidade
- ativo
- criadoEm

O relacionamento com Usuario é 1:1. O perfil profissional é independente dos estabelecimentos aos quais o profissional está vinculado.

### ProfissionalEstabelecimento

Representa o vínculo entre um profissional e um estabelecimento.

Principais atributos:
- id
- profissional
- estabelecimento
- origem
- status
- criadoPor
- criadoEm
- respondidoEm
- expiraEm

Origens possíveis:
- CONVITE
- SOLICITACAO

Status possíveis:
- PENDENTE
- ATIVO
- RECUSADO
- ENCERRADO

O vínculo permite controlar a participação do profissional em cada estabelecimento.

### CategoriaServico

Representa uma categoria de serviços pertencente a um estabelecimento.

Principais atributos:
- id
- estabelecimento
- nome
- descricao
- ativo
- criadoEm

### Servico

Representa um serviço oferecido por um estabelecimento.

Principais atributos:
- id
- categoria
- estabelecimento
- nome
- descricao
- preco
- duracaoMinutos
- ativo
- criadoEm

Cada serviço pertence a uma categoria e a um estabelecimento.

### ProfissionalServico

Representa a oferta de um serviço por um profissional em determinado estabelecimento.

Principais atributos:
- id
- vinculo
- servico
- precoPersonalizado
- duracaoPersonalizadaMinutos
- ativo
- criadoEm

O preço e a duração podem ser personalizados para cada profissional.

Quando não há personalização, são utilizados os valores cadastrados no serviço original.

A combinação entre vínculo e serviço possui restrição de unicidade.

### Disponibilidade

Representa os horários recorrentes de atendimento de um profissional em determinado estabelecimento.

Principais atributos:
- id
- vinculo
- diaSemana
- horaInicio
- horaFim
- ativo

Dias da semana:
- SEGUNDA
- TERCA
- QUARTA
- QUINTA
- SEXTA
- SABADO
- DOMINGO

A disponibilidade pertence ao vínculo profissional-estabelecimento.

### BloqueioHorario

Representa um intervalo específico em que o profissional não estará disponível.

Principais atributos:
- id
- vinculo
- inicio
- fim
- motivo
- criadoEm

O bloqueio pertence ao vínculo profissional-estabelecimento.

### Agendamento

Representa uma reserva realizada por um cliente para um serviço oferecido por um profissional.

Principais atributos:
- id
- cliente
- oferta
- inicio
- fim
- duracaoMinutos
- preco
- status
- observacao
- motivoCancelamento
- criadoEm
- atualizadoEm
- versao

Status possíveis:
- PENDENTE
- CONFIRMADO
- CONCLUIDO
- CANCELADO

O agendamento registra o preço e a duração efetivos no momento da criação, preservando o histórico mesmo que o serviço ou a oferta sejam alterados posteriormente.

A entidade utiliza controle de concorrência otimista por meio de `@Version`.

Os estados PENDENTE, CONFIRMADO e CONCLUIDO são considerados na ocupação do horário. CANCELADO libera o horário.

### Avaliacao

Representa a avaliação de um atendimento concluído.

Principais atributos:
- id
- agendamento
- nota
- comentario
- criadoEm

Cada avaliação pertence a um único agendamento. A nota deve estar entre 1 e 5, e somente atendimentos concluídos podem ser avaliados.

## 3. Relacionamentos

| Relacionamento | Cardinalidade |
|---|---|
| Usuario proprietário — Estabelecimento | 1:N |
| Usuario — Profissional | 1:0..1 |
| Profissional — ProfissionalEstabelecimento | 1:N |
| Estabelecimento — ProfissionalEstabelecimento | 1:N |
| Estabelecimento — CategoriaServico | 1:N |
| CategoriaServico — Servico | 1:N |
| Estabelecimento — Servico | 1:N |
| ProfissionalEstabelecimento — ProfissionalServico | 1:N |
| Servico — ProfissionalServico | 1:N |
| ProfissionalEstabelecimento — Disponibilidade | 1:N |
| ProfissionalEstabelecimento — BloqueioHorario | 1:N |
| Usuario cliente — Agendamento | 1:N |
| ProfissionalServico — Agendamento | 1:N |
| Agendamento — Avaliacao | 1:0..1 |

## 4. Fluxo de vínculo profissional

O sistema permite dois fluxos:

### Convite pelo estabelecimento

1. O proprietário ou responsável envia um convite ao profissional.
2. É criado um vínculo com origem CONVITE e status PENDENTE.
3. O profissional pode aceitar ou recusar.
4. Ao aceitar, o vínculo passa para ATIVO.

### Solicitação pelo profissional

1. O profissional solicita vínculo com um estabelecimento.
2. É criado um vínculo com origem SOLICITACAO e status PENDENTE.
3. O estabelecimento analisa a solicitação.
4. O estabelecimento pode aprovar ou recusar.
5. Ao aprovar, o vínculo passa para ATIVO.

O vínculo ativo é a base para a associação de serviços, disponibilidades e bloqueios daquele profissional ao estabelecimento.

## 5. Regras de negócio importantes

- Um usuário proprietário pode administrar vários estabelecimentos.
- Cada estabelecimento possui um proprietário.
- O perfil profissional é associado a um usuário.
- Um profissional pode possuir vínculos com diferentes estabelecimentos.
- A oferta de um serviço depende do vínculo entre profissional e estabelecimento.
- Preço e duração podem ser personalizados por profissional.
- Disponibilidades e bloqueios pertencem ao vínculo profissional-estabelecimento.
- O agendamento registra preço e duração para preservar o histórico.
- Somente agendamentos pendentes podem ser confirmados.
- Somente agendamentos confirmados podem ser concluídos.
- O cancelamento registra o motivo informado, quando fornecido.
- O reagendamento retorna o agendamento ao estado PENDENTE.
- Somente atendimentos concluídos podem receber avaliação.
- Cada agendamento pode possuir no máximo uma avaliação.

## 6. Segurança e isolamento de dados

O sistema utiliza autenticação JWT e controle de acesso por usuário autenticado.

As operações sobre estabelecimentos, profissionais, vínculos, serviços e agendamentos devem respeitar o escopo de autorização correspondente.

A validação de propriedade e vínculo deve ocorrer no servidor, sem confiar apenas nos identificadores enviados pelo cliente.