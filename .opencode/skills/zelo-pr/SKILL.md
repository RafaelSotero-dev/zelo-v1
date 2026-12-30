---
name: zelo-pr
description: QA do zelo-v1 abre/retoma PR e integra após duas aprovações estáticas no SHA publicado.
---

# Skill de PR do QA — zelo-v1

Somente QA independente executa este procedimento. Ler `AGENTS.md`,
`docs/PLANO.md`, `docs/DESIGN.md` e `docs/FLUXO.md`. Usar `git` e `gh`
oficiais; não presumir scripts, workflows, proteções ou checks. Não executar
testes, compilação, lint, emulador, MCP, Maestro ou outro gate local. Nunca usar
bypass, merge local/direto, `--force`,
ou publicar aceite sem PASS final. Se alguma validação falhar ou estado remoto
for ambíguo, parar e reportar ao PM, preservando branch e worktree.

## Pré-condições

- Duas rodadas independentes de QA passaram no mesmo SHA completo publicado;
  a segunda rodada revalidou escopo, diff, aceite e árvore limpa.
- Estar na worktree exclusiva da task. Capturar ID, caminho, branch,
  `git status -sb`, SHA HEAD, SHA base e `git worktree list`.
- Confirmar explicitamente `git remote get-url origin` como
  `https://github.com/RafaelSotero-dev/zelo-v1.git` (ou URL SSH equivalente do
  mesmo repo), autenticação `gh` para esse repo, branch `task/<ID>` e HEAD igual
  ao SHA aprovado. Não trocar remoto nem usar clone/projeto anterior.
- `git fetch origin`; `origin/main` deve continuar no SHA base informado para a
  task, e esse SHA deve ser ancestral do HEAD. Se main avançou, há divergência
  ou conflito, parar: não fazer merge/rebase automático. Obter nova instrução,
  atualizar a task e repetir as duas rodadas no SHA resultante.
- A branch task deve estar publicada com `origin/task/<ID>` igual ao SHA
  aprovado. Se ainda não publicada, publicar somente essa branch explicitamente
  autorizada; se a ref remota divergir, parar e reportar.

## Confirmar proteção atual

Consultar, sem alterar configurações, as regras efetivas da branch `main` no
GitHub do repo explícito (Rulesets e, quando aplicável, proteção clássica,
usando `gh api`). Confirmar PR obrigatório, aplicabilidade a administradores,
exigência de branch atualizada antes de merge e check obrigatório `Zelo QA`.
Revalidar também no momento do merge. Se regra faltar, estiver ambígua ou
inacessível, parar e reportar; nunca habilitar/desabilitar proteção nesta skill.

## Publicar o parecer e abrir/retomar PR

Somente depois do PASS final das duas rodadas, publicar no SHA aprovado o status
`Zelo QA=success` via API de status do GitHub (`gh api`), indicando task, base,
SHA e síntese do aceite. Usar o contexto exato `Zelo QA`; o status deve ser
criado por QA no commit exato, nunca em HEAD diferente. Em caso de FAIL, publicar
`failure` somente no SHA revisado se o contrato da task exigir, e parar. Não
usar status success para liberar um SHA novo.

Encontrar PR existente com `gh pr list --head task/<ID> --base main --repo
RafaelSotero-dev/zelo-v1`. Esse filtro recebe o nome da branch, sem
`owner:branch`. Se não houver, abrir por `gh pr create` no repo exato, sem
duplicar PR. Validar no PR que repo de origem é `RafaelSotero-dev/zelo-v1`
(não fork), repo destino é esse mesmo, head branch é `task/<ID>`, base é
`main` e head SHA é exatamente o aprovado/publicado. Listagem/resultado
ambíguo, fork, outro repo, branch, base ou SHA exige parar e reportar. Título
e descrição devem informar task, base, SHA, escopo e evidências de QA.

## Checks, revalidação e merge

Acompanhar o PR e os checks remotos do GitHub. No bootstrap documental, `Zelo
QA` é check obrigatório real; ainda não há CI Android/API 35 nem check de
bootstrap. Não inventar nem esperar checks inexistentes. Após implantação de CI
de regressão API 35, todos os checks aplicáveis são obrigatórios: check ausente,
pendente ou falho bloqueia o merge.

Imediatamente antes do merge, revalidar: repo/remoto explícito; proteção de
`main`; PR aberto com base `main` e head `task/<ID>`; SHA do head igual ao
aprovado/publicado; `origin/main` e estado de atualização da branch de acordo
com a regra; status `Zelo QA` success no SHA exato; todos os checks remotos
aplicáveis verdes e conversas/estado do PR sem bloqueios. Se o SHA mudou ou
main avançou e invalida atualidade, parar; nunca atualizar a branch ou aprovar
novo SHA sem nova revisão completa.

Somente QA faz merge protegido pelo GitHub, sem admin override nem bypass,
usando explicitamente `gh pr merge <numero> --repo RafaelSotero-dev/zelo-v1
--match-head-commit <SHA-aprovado>` e o método permitido pela proteção. Nunca
integrar diretamente/localmente. Confirmar no GitHub o merge concluído e SHA de
merge; se a confirmação faltar, não limpar.

## Limpeza conservadora

Após merge confirmado, verificar que ninguém usa a worktree. Preservar checkout
principal e branches de outras tasks. Remover apenas a worktree desta task e
sua branch local/remota somente se a remoção for inequívoca e autorizada pela
política do repo; sem `--force`, sem apagar refs alheias ou dados não
integrados. Se for preciso sair da worktree, fazê-lo antes de removê-la. Em
qualquer dúvida, não limpar; reportar estado ao PM.

Relatar ao PM task, duas rodadas/SHA aprovado, PR/URL, checks, SHA de merge e
limpeza efetuada ou pendente. Esta skill não cria CI nem executa gates locais.
