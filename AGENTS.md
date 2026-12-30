# Zelo — contrato de trabalho

## Objetivo e limites

Aplicativo Android de um APK, não um SO/ROM ou app iOS, para uma tela previsível
com apps escolhidos pelo cuidador e proteção contra saídas acidentais. Sem
anúncios, microtransações ou assinatura; não promete resistir a ataques
deliberados. O repositório inicia do zero: documentação não significa que
qualquer requisito ou funcionalidade esteja entregue.

## Contrato de produto

- **F1 Home:** relógio, ícones e nomes grandes, ordem/tamanho configuráveis;
  Início retorna à Home e ela é recuperada após reinício/desbloqueio.
- **F2 Apps:** selecionar apps instalados; perfil inicial sugerido: Telefone,
  SMS, WhatsApp, YouTube, Câmera e Galeria. Usar apps originais, sem limitar
  tempo/conteúdo; preservar volume, chamadas, notificações e compartilhamento
  entre apps autorizados.
- **F3 Proteção:** Device Owner e Lock Task multiapp; impedir acesso casual a
  apps não autorizados, Recentes, Ajustes e instalação/remoção fora da
  administração.
- **F4 Cuidador:** PIN para editar perfil, acessar Ajustes temporariamente,
  trocar PIN, suspender e reativar. Encerrar sessão ao bloquear ou após 2 min
  sem atividade; persistir perfil localmente.
- **F5 Emergência:** tela própria, acessível sem PIN do cuidador, com polícia,
  bombeiros, ambulância e defesa civil. Cuidador configura número adequado à
  região por categoria, sem números universais/hardcode. Categoria configurada
  abre discador nativo preenchido, sem chamada; sem configuração abre discador
  vazio para digitação manual. Manter emergência do sistema na tela bloqueada;
  a tela própria não precisa estar disponível no lockscreen e não contorna
  keyguard. Atalho de contato escolhido exige confirmação.
- **F6 Recuperação:** diagnóstico de provisionamento, recuperação e retirada
  controlada da gestão, explicando efeitos.
- **N1 Plataforma:** Kotlin, Android 15+, `minSdk` 35. Única API homologada é
  35; sem alegação de cobertura OEM/hardware universal. Sem root, servidor, ROM
  customizada ou serviço de acessibilidade para bloqueio.
- **N2 Acessibilidade:** pt-BR em recursos traduzíveis, TalkBack, contraste de
  texto ≥ 4,5:1, alvos ≥ 56 dp e fonte a 200% sem perder ações.
- **N3 Privacidade:** offline, permissões mínimas, sem telemetria, PIN em claro,
  dados pessoais em logs ou segredos versionados.
- **N4 Recuperação:** falhas não podem prender usuário; antes de liberar,
  avaliar reboot, atualização e perda de apps.
- **N5 Entrega futura:** GPL-3.0, build reproduzível com wrapper e versões
  fixadas. CI somente no GitHub para prevenir regressão na API 35 quando houver
  código/testes; não existe CI implantada neste bootstrap.

Histórias e aceite: U1 reconhecer apps e voltar à mesma Home inclusive após
reinício (F1–2); U2 atender ligação com tela apagada, ajustar volume e enviar
foto por WhatsApp (F2); U3 chegar ao discador de emergência sem PIN (F5); U4
persistir seleção/tamanho e negar edição com PIN incorreto (F1/F4); U5 Recentes,
links e notificações não exporem Ajustes/apps proibidos (F3); U6 expirar sessão,
recuperar perfil e testar saída documentada (F4/F6).

## Regras de contribuição

- KISS: solução simples, APIs oficiais, mudanças pequenas; evitar abstrações e
  dependências especulativas.
- **Papéis e delegação:** PM coordena dependências, escopo, aceite e delegação.
  Dev1 cuida de UI/Compose; Dev2, integração, recuperação e E2E; Dev3,
  Device Owner e políticas; Dev4, perfil, PIN e manutenção, conforme o plano.
  Dev1–Dev4 são especialidades, não etapas sequenciais: PM delega cada task
  conforme seu escopo e dependências.
- QA é independente de implementação: revisa a entrega por SHA e aceite sem
  executar testes localmente, conduz o PR e só integra após checks remotos
  aplicáveis verdes. Segue `.opencode/skills/zelo-pr/SKILL.md`, procedimento
  autocontido que usa Git/GitHub diretamente, sem scripts/CI de outro
  repositório.
- Código, manifest, configuração, testes e histórico são fonte da verdade.
  Quando divergirem do aceite ou faltar evidência, documente a lacuna e consulte
  PM; não invente comportamento nem reduza aceite para passar.
- Antes de implementar, leia `docs/DESIGN.md`, `docs/PLANO.md` e
  `docs/FLUXO.md`.
- Cada task tem branch e worktree exclusivas; nunca edite checkout principal,
  compartilhe worktree entre implementadores ou integre diretamente na main.
  Testes, revisão e correções auxiliares pertencem à worktree da mesma task,
  com um escritor por vez.
- QA segue a skill local `.opencode/skills/zelo-pr/SKILL.md` para revisão,
  parecer, PR e integração. A CI de regressão não existe ainda e não é gate
  local deste bootstrap.
- Provas de morte de processo/reboot do PIN são necessárias antes de liberar
  essa capacidade; checks remotos aplicáveis futuros devem fazê-las em AVD
  descartável API 35. QA local faz apenas análise de diff/código/aceite: não há
  obrigação de executar testes, compilação, lint, emulador, MCP ou Maestro.
  Nunca iniciar chamadas reais de emergência, nem usar aparelho pessoal em
  provas destrutivas.
