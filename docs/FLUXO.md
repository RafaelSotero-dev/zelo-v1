# Fluxo de trabalho

Este repositório é novo e ainda não tem CI nem skill própria. O fluxo abaixo é
mínimo: não importar MCP, Maestro, gates, workflows ou scripts do repositório
anterior.

## Papéis

- **PM:** coordena dependências, delimita escopo e aceite e delega tasks.
- **Dev1:** UI/Compose.
- **Dev2:** integração, recuperação e E2E.
- **Dev3:** Device Owner e políticas.
- **Dev4:** perfil, PIN e manutenção, conforme o plano.
- **QA:** independente de implementação; revisa cada entrega por SHA/aceite sem
  executar testes localmente, conduz o PR e só integra após checks remotos
  aplicáveis verdes.

Dev1–Dev4 são especialidades e não etapas sequenciais obrigatórias. PM escolhe
quem recebe cada task segundo escopo e dependências.

## Branches e worktrees

Cada task usa branch e worktree exclusivas. Antes de editar, confirme `pwd`,
`git status -sb`, `git worktree list`, branch e SHA base. Não editar checkout
principal, não compartilhar worktree entre escritores e não integrar
diretamente na main. Testes, revisão e correções auxiliares permanecem na
worktree da task, um escritor por vez. Commits devem conter somente escopo
reservado. Não publicar/push, abrir PR ou integrar sem instrução explícita do
PM.

## Desenvolvimento e QA

1. PM entrega ID, caminho absoluto, SHA base, escopo, dependências e aceite.
2. Implementador lê `AGENTS.md`, `docs/PLANO.md` e `docs/DESIGN.md`, confere a
   worktree e implementa somente a task.
3. Dev registra evidências relevantes e faz commit isolado; entrega árvore limpa.
4. QA revisa por SHA escopo, diff contra a base, código/documentação, aceite e
   segurança. Não há obrigação de rodar build, testes, lint, emulador, pipeline,
   MCP ou Maestro localmente. Para task documental, a análise é documental.
5. Correções ficam na mesma worktree; mudança invalida aceite anterior e exige
   nova revisão por QA. QA conduz o PR; só integra com checks remotos aplicáveis
   verdes. Reportar SHA final e evidências ao PM.

## Plataforma e provas

Alvo é Android 15+, `minSdk` 35, única API homologada 35. Não presumir
comportamento OEM nem declarar cobertura universal. CI só no GitHub, quando
existirem código e testes, para prevenir regressões na API 35. Não existe CI
implantada neste bootstrap e não se cria workflow nesta task.

Requisitos funcionais continuam exigindo prova adequada antes de liberar a
funcionalidade. Provas que demandam execução, incluindo morte do processo e
reboot da sessão/PIN, pertencem aos checks remotos aplicáveis na CI GitHub
futura, em AVD descartável API 35; não se exige harness/workflow específico
legado. Não usar aparelho pessoal para prova destrutiva, não realizar chamadas
reais de emergência e não versionar segredos/dados pessoais.
