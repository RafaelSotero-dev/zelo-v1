# Zelo

Launcher Android acessível e previsível para idosos e pessoas que precisam de
uma tela simples, com apps escolhidos pelo cuidador e proteção contra saídas
acidentais. É um APK, não um sistema operacional/ROM; não há versão iOS,
anúncios, assinatura ou promessa de resistência a ataques deliberados.

O projeto começa do zero. Nenhuma funcionalidade está implementada ou deve ser
considerada entregue. Requisitos, sequência e aceite estão em
[docs/PLANO.md](docs/PLANO.md); arquitetura e limites em
[docs/DESIGN.md](docs/DESIGN.md); processo de contribuição em
[docs/FLUXO.md](docs/FLUXO.md).
O procedimento de PR e integração exclusivo do QA está em
[.opencode/skills/zelo-pr/SKILL.md](.opencode/skills/zelo-pr/SKILL.md).

Alvo inicial: Android 15 (API 35), `minSdk` 35, e somente API 35 homologada.
Não há CI implantada nem obrigação de executar build, testes, lint ou emulador
localmente. Provas comportamentais executáveis devem ocorrer em checks remotos
aplicáveis da futura CI GitHub, em AVD descartável API 35. O status obrigatório
`Zelo QA` já é real; CI Android/API 35 ainda não está implantada. Nunca execute
chamadas reais de emergência nem use aparelho pessoal para provas de gestão.

Licença: GPL-3.0-or-later.

## Prévia Android

O módulo `:app` contém uma prévia visual Compose simples, sem privilégios ou
ações de proteção/telefonia. Requer JDK 17 e Android SDK Platform 35. Para
gerar o APK debug: `./gradlew :app:assembleDebug`.
