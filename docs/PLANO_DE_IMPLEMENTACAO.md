# Plano de implementação e entrega — AgendaPro

Este documento registra o estado de desenvolvimento do AgendaPro, separando funcionalidades implementadas de atividades que ainda precisam de validação, complementação ou desenvolvimento.

A marcação de uma funcionalidade como implementada não substitui a necessidade de testes e demonstração durante a entrega acadêmica.

## Etapa 1 — Ambiente e estrutura

- [x] Estrutura monorepo com backend, frontend e documentação.
- [x] PostgreSQL configurado com Docker Compose.
- [x] Spring Boot e Maven configurados.
- [x] React, TypeScript e Vite configurados.
- [x] Configuração de conexão com PostgreSQL.
- [x] Configuração de variáveis de ambiente.
- [ ] Validar inicialização completa em ambiente limpo.
- [ ] Validar health check após inicialização do backend.
- [ ] Validar comunicação entre frontend e backend após inicialização.

## Etapa 2 — Domínio e persistência

- [x] Entidade Usuario.
- [x] Papéis múltiplos de usuário.
- [x] Entidade Estabelecimento associada ao proprietário.
- [x] Perfil Profissional associado a Usuario.
- [x] Vínculo ProfissionalEstabelecimento.
- [x] Origem e status de vínculo.
- [x] CategoriaServico.
- [x] Servico.
- [x] ProfissionalServico.
- [x] Disponibilidade.
- [x] BloqueioHorario.
- [x] Agendamento.
- [x] Avaliacao.
- [x] Estados de agendamento e vínculo.
- [x] Índices e restrições declarados nas entidades.
- [ ] Avaliar estratégia formal de migrações de banco de dados.
- [ ] Revisar integridade e restrições de unicidade do domínio.

## Etapa 3 — Autenticação e segurança

- [x] Cadastro de usuários.
- [x] Cadastro de proprietários.
- [x] Autenticação com login.
- [x] Criptografia de senhas com BCrypt.
- [x] Autenticação JWT.
- [x] Filtro de autenticação JWT.
- [x] Configuração de rotas públicas e autenticadas.
- [x] Configuração CORS para desenvolvimento local.
- [x] Consulta e atualização de perfil autenticado.
- [ ] Testar todos os fluxos de autorização por papel.
- [ ] Testar isolamento entre estabelecimentos de proprietários diferentes.
- [ ] Testar tentativas de acesso a recursos de outros usuários.
- [ ] Revisar configurações de segurança para ambiente de produção.

## Etapa 4 — API e regras de negócio

### Usuários e estabelecimentos

- [x] Cadastro e autenticação.
- [x] CRUD de estabelecimentos.
- [x] Consulta pública de estabelecimentos.
- [x] Listagem de estabelecimentos do proprietário autenticado.
- [ ] Investigar e corrigir erro 500 identificado na listagem de estabelecimentos do proprietário.

### Profissionais e vínculos

- [x] Criação e atualização de perfil profissional.
- [x] Envio de convites.
- [x] Aceitação e recusa de convites.
- [x] Solicitação de vínculo.
- [x] Aprovação e recusa de solicitações.
- [x] Encerramento de vínculo.
- [x] Consulta de profissionais vinculados.

### Serviços e agenda

- [x] CRUD de categorias.
- [x] CRUD de serviços.
- [x] Associação de serviços a profissionais.
- [x] Personalização de preço e duração.
- [x] Cadastro e atualização de disponibilidades.
- [x] Cadastro e atualização de bloqueios.
- [x] Consulta de horários livres.
- [ ] Validar todos os cenários de conflito de agenda.

### Agendamentos e avaliações

- [x] Criação de agendamentos.
- [x] Consulta de agendamentos.
- [x] Confirmação de agendamentos.
- [x] Cancelamento de agendamentos.
- [x] Conclusão de atendimentos.
- [x] Reagendamento.
- [x] Consulta de clientes do estabelecimento.
- [x] Avaliação de atendimentos concluídos.
- [ ] Testar concorrência em reservas simultâneas.
- [ ] Validar todos os cenários de transição de status.

## Etapa 5 — Front-end

- [x] Estrutura React com TypeScript e Vite.
- [x] Rotas da aplicação.
- [x] Autenticação e gerenciamento de sessão.
- [x] Cadastro e login.
- [x] Área do proprietário.
- [x] Gestão de estabelecimentos.
- [x] Gestão de profissionais e vínculos.
- [x] Gestão de categorias e serviços.
- [x] Gestão de disponibilidade e bloqueios.
- [x] Área profissional.
- [ ] Revisar o fluxo completo de navegação do cliente.
- [ ] Validar o fluxo completo de agendamento pelo frontend.
- [ ] Validar a apresentação e o envio de avaliações pelo frontend.
- [ ] Corrigir erros identificados durante a integração.
- [ ] Realizar testes de usabilidade e responsividade em diferentes dispositivos.

## Etapa 6 — Testes e qualidade

- [x] Testes automatizados de backend já existentes.
- [x] Testes de serviços com JUnit/Mockito.
- [ ] Ampliar testes de controladores.
- [ ] Ampliar testes de integração com PostgreSQL.
- [ ] Testar autorização e isolamento multi-estabelecimento.
- [ ] Implementar ou ampliar testes automatizados do frontend.
- [ ] Validar documentação Swagger.
- [ ] Revisar tratamento global de exceções.
- [ ] Executar testes completos após a integração final.
- [ ] Validar build de produção do frontend.

## Etapa 7 — Documentação e entrega

- [x] README com tecnologias e instruções de execução.
- [x] Documentação de modelagem.
- [x] Documentação de endpoints.
- [x] Plano de implementação.
- [ ] Revisar documentação após os testes finais.
- [ ] Preparar coleção de requisições para demonstração da API.
- [ ] Revisar configuração Docker para entrega.
- [ ] Preparar ambiente de demonstração.
- [ ] Organizar evidências de execução e testes.
- [ ] Conferir commits e contribuições de cada integrante.
- [ ] Preparar apresentação do projeto.

## Consultas e demonstrações importantes

1. Consulta de estabelecimentos por nome.
2. Consulta de estabelecimentos por proprietário.
3. Consulta de serviços por categoria e estabelecimento.
4. Consulta de profissionais ativos por estabelecimento.
5. Consulta de horários livres.
6. Consulta de agendamentos por período.
7. Consulta de agendamentos por status.
8. Consulta paginada e ordenada de agendamentos.
9. Consulta de clientes de um estabelecimento.
10. Consulta de avaliações de um estabelecimento.

## Organização do grupo

O desenvolvimento deve ser organizado por módulos funcionais, garantindo que os integrantes participem das diferentes camadas do projeto.

A divisão de tarefas deve permitir que cada integrante contribua com:
- Back-end e regras de negócio.
- Endpoints e integração da API.
- Front-end e experiência do usuário.
- Testes e documentação.

Cada integrante deve realizar commits que representem suas contribuições reais, utilizando sua própria identificação no GitHub.

## Critério de conclusão

O projeto será considerado pronto para entrega quando:

- O backend e frontend executarem corretamente.
- Os principais fluxos puderem ser demonstrados.
- As regras de autenticação e autorização forem validadas.
- Os testes automatizados forem executados com sucesso.
- A documentação estiver alinhada ao código.
- O repositório apresentar as contribuições reais dos integrantes.
- A equipe conseguir explicar a arquitetura, as entidades e as regras de negócio.