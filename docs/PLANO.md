# Plano de ação

PM distribui cada task somente após merge de suas dependências aplicáveis.
Cada task tem aceite explícito;
estado corrente deve ser acompanhado em issues/PRs quando o fluxo do repositório
for estabelecido. Este plano migra o backlog de produto do Zelo anterior, mas
**nenhuma task está concluída** neste repositório novo.

## Backlog de produto

| ID legado | Task e dependências | Escopo e aceite |
|---|---|---|
| Z001 | Base Android — sem dependências de produto | Criar `:app`, wrapper/JDK/Compose, licença, manifest e contratos mínimos de design. APK debug instala e abre prévia sem privilégios. |
| Z003 | Device Owner — Z001 | Provar propriedade, saída e recuperação em AVD descartável API 35. Registrar resultados/limitações sem impor bloqueio persistente. |
| Z004 | Home — Z001 | Grade de dados de teste, relógio e ações acessíveis. Preservar cobertura automatizada de 320 dp e fonte 200%; avaliação manual com TalkBack na homologação; botão Início real e retorno persistente provados em Z010/Z012 (U1). |
| Z005 | Apps, intents e telefonia — Z001 | Catálogo/intents para apps, telefonia e emergência. Simular app ausente, múltiplos handlers e câmera sem permissão (U2–3). |
| Z006 | Perfil — Z001 | Validar, persistir e recuperar perfil; testar duplicados, corrupção e restart (U4). |
| Z007 | PIN e sessão — Z006 | Cadastro, validação, troca e expiração; erro repetido, bloqueio, morte de processo, reboot e perda de chave (U4/U6). Checks remotos aplicáveis provam primeiro a morte do processo e depois o reboot em AVD descartável API 35, sem chamadas reais ou aparelho pessoal. Revisar evidências antes de liberar; não criar harness específico legado. |
| Z008 | Recuperação/retirada — Z003, Z005, Z007 | Recuperação autenticada, retirada e guia de administração ADB; ensaiar reversão após falha parcial antes de liberar política (U6). |
| Z009 | Integração de prévia — Z004–Z007 | Conectar Home, discador, contatos e editor. Validar salvar/cancelar e perfil distinto do exemplo (U1–4). |
| Z010 | Política — Z008, Z009, Z017 | Home persistente, lista técnica mínima, restrições, notificações e reboot. Retorno real pelo botão Início; validar links, Recentes e rollback sem bloquear chamadas (U1–3/U5). Integrar prova Z017 antes de impor quiosque. |
| Z011 | Manutenção — Z010 | Manutenção temporária/reaplicação após timeout, reboot ou falha. Provar retorno de Ajustes e negar acesso sem PIN (U6). |
| Z012 | Homologação — Z011 | Guia de instalação, atualização, recuperação e desprovisionamento; comprovar U1–U6 na API 35 em checks remotos aplicáveis. Preservar cobertura automatizada de layout em 320 dp e fonte 200%, além da avaliação manual de acessibilidade incluindo TalkBack. |
| Z013 | Publicação — Z012 | Validar licença, assinatura externa ao Git, checksum e atualização sobre versão anterior de teste. Publicar somente com homologação/autorização. |
| Z017 | Emergência — Z007, Z009 | Tela própria sem PIN e configuração/salvamento/cancelamento de números por categoria. Categorias configuradas abrem discador preenchido sem chamada; não configuradas abrem discador manual vazio. Checks remotos aplicáveis verificam emergência sem PIN, acesso do sistema no lockscreen e rollback; persistência/migração e acessibilidade 320 dp/fonte 200% em API 35. Não efetuar chamadas reais. |

Z002 é substituída como descrito abaixo e não é dependência de produto. Tasks
com provas de comportamento mantêm seus aceites; checks remotos na CI futura
devem cobrir regressões na API 35 quando houver código/testes. Não há obrigação
local de executar testes, compilação, lint, emulador ou pipeline.

## Rastreabilidade de processo legado

| IDs legados | Destino |
|---|---|
| Z000 | Substituída por V1-001 (bootstrap documental). A proteção real de `main` com PR obrigatório, inclusive para administradores, é pré-requisito para integração pelo QA, não gate de CI. Hooks e agentes legados não migram; gates antigos de CI ficam fora do escopo. |
| Z002 | Substituída: não exigir execução local de pipeline/build/testes/lint/emulador. CI somente no GitHub, para prevenir regressão na API 35 quando houver código/testes; checks remotos aplicáveis podem carregar provas necessárias de comportamento. |
| Z014 | Substituída pela decisão de plataforma: Android 15+, minSdk 35, única API homologada 35. Baseline API 31/35 e cobertura OEM legados fora de escopo. |
| Z015 | Fora do escopo: agente de integração, skill e scripts específicos do clone anterior não migram. |
| Z016 | Conteúdo de produto preservado em F5, Z017 e `DESIGN.md`; task PM de formalização já incorporada documentalmente, não entregue como funcionalidade. |
| Z019 | Fora do escopo: workflow manual, checks, dispatch remoto e contrato de harness não migram. Prova de processo/reboot do PIN continua requisito de produto em Z007, em checks remotos aplicáveis usando AVD descartável API 35. |
| Z020 | Histórico de processo sem task de produto migrável; fora de escopo, sem gate. |
| Z021 | Decisões incorporadas neste contrato/plano; task de formalização substituída por V1-001, não considerada entrega de produto. |

## Ordem orientativa

Z003–Z006 podem avançar em paralelo após suas dependências. Serializar mudanças
futuras em Gradle, manifest e composição da Activity. Falha de emergência,
chamada, retorno ou recuperação bloqueia a entrega correspondente; abrir task
corretiva e repetir cenários nos checks remotos aplicáveis. Emergência é sempre
validada sem chamada real. QA local analisa diff/código/aceite, sem obrigação
de rodar gates técnicos.
