# Design do Zelo

## Experiência

```text
          14:35                 ← cinco toques em 3 s → PIN
       segunda-feira
  [ Telefone ] [ WhatsApp  ]
  [ YouTube  ] [ Câmera    ]
  [ Galeria  ] [ Mensagens ]
  [      Emergência        ]
```

Material 3, fundo `#FAFAFA`, texto `#171717`, emergência `#971B1B` com texto
branco. Margens 16 dp, espaços 12 dp, ícones originais 64 dp e rótulos a partir
de 20 sp. Grade rolável, uma coluna se necessário, emergência fixa acima da
navegação. Respeitar insets e não exigir gestos para ações diárias. Ação
acessível “Administração” no relógio também exige PIN.

Administração: Apps e ordem → Aparência → Contatos → Emergência (números por
categoria) → PIN → Manutenção → Retirar gestão. Mostrar prévia, permitir
cancelar sem salvar e confirmar operações destrutivas separadamente.

A tela própria de emergência na Home, acessível sem PIN, apresenta polícia,
bombeiros, ambulância e defesa civil. O cuidador configura o número regional
apropriado em cada categoria; não há números universais nem valores
hardcoded. Categoria configurada abre o discador nativo com o número preenchido
e não inicia chamada. Categoria sem número abre o discador para digitação
manual, vazio. Isso não disponibiliza a tela própria no lockscreen nem contorna
keyguard; a emergência oferecida pelo sistema na tela bloqueada permanece.
Atalhos de contatos escolhidos mantêm confirmação antes de abrir.

## Arquitetura pretendida

Um módulo `:app`, Kotlin e Compose:

| Área | Responsabilidade e fronteira |
|---|---|
| `home` | Activity HOME/DEFAULT e UI; recebe estado e envia eventos, sem decisões de política. |
| `apps` | PackageManager, papéis padrão e intents; resolve componentes instalados, sem presumir pacotes OEM. |
| `profile` | Persistência local: versão, lista ordenada de IDs, tamanho, contatos e dados de emergência configurados por categoria. Publica somente perfil validado; não prescreve formato externo. |
| `admin` | Sessão em memória, relógio monotônico, PIN com verificador derivado/sal e proteção Keystore, atraso progressivo; excluir segredos de backup. |
| `policy` | DeviceAdminReceiver e DevicePolicyManager; verificar propriedade, aplicar, ler de volta e desfazer políticas próprias. |

Fluxo: **preparação → prévia → protegido ⇄ manutenção → retirada**. Sem Device
Owner, oferecer prévia explicitamente sem bloqueio. Antes de ativar, exigir PIN,
Home válida, telefonia/emergência verificadas e saída ensaiada. Nunca iniciar
Lock Task com tela bloqueada nem cair em fixação de tela. Após desbloqueio,
reconciliar políticas e último perfil válido. Em falha, desfazer a mudança e
mostrar diagnóstico com acesso à emergência e recuperação autenticada.

Separar apps visíveis da lista técnica mínima (Zelo, apps escolhidos,
componentes necessários de chamadas e seleção de mídia). Validar destinos
externos, inclusive atividades na mesma tarefa. Considerar
`LOCK_TASK_FEATURE_BLOCK_ACTIVITY_START_IN_TASK`, Home, keyguard, notificações
e informações do sistema; omitir Overview. Não liberar Ajustes inteiro para
resolver dependências e não desativar pacotes do sistema em massa.

Validar comportamento genérico somente em Android 15/API 35; peculiaridades OEM
não fazem parte do critério. Manutenção distingue editor interno de saída
temporária para Ajustes. Não confiar em timer Compose em segundo plano: provar
retorno com processo encerrado antes de habilitar saída externa. Retirada
restaura restrições próprias, Home e sai do quiosque; distinguir suspensão de
remoção do Device Owner, documentar quando reset for necessário e não presumir
que `dpm remove-active-admin` funcione em produção.

Referências: [Lock Task](https://developer.android.com/work/dpc/dedicated-devices/lock-task-mode) · [DevicePolicyManager](https://developer.android.com/reference/android/app/admin/DevicePolicyManager).
