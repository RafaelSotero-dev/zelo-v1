# Z003 — Device Owner / recuperação

## Escopo seguro

O receiver está registrado para permitir a consulta do estado do administrador.
Não declara políticas, não chama `setLockTaskPackages`, não entra em Lock Task
e não provisiona Device Owner. Nenhuma restrição persistente é aplicada por
este APK. A consulta de propriedade deve usar
`DevicePolicyManager.isDeviceOwnerApp(packageName)`; estar ativo como
administrador não prova propriedade.

## Roteiro de prova manual (AVD descartável, API 35)

Pré-condições: AVD criado exclusivamente para descarte, sem conta/dados pessoais;
APK debug instalado; `adb` apontando para esse AVD; nenhuma chamada de
emergência. Não usar dispositivo pessoal.

1. Verificar API do dispositivo: `adb shell getprop ro.build.version.sdk`
   deve retornar `35`.
2. Instalar o APK e provisionar somente no AVD limpo (o provisionamento de DO
   exige dispositivo sem contas/usuários configurados):
   `adb shell dpm set-device-owner org.zelo.app/.ZeloDeviceAdminReceiver`
3. Verificar `adb shell dpm list-owners`; confirmar proprietário e pacote.
   Consultar também `DeviceOwnerDiagnostics.inspect()` e registrar os campos
   `isDeviceOwner=true` e `isAdminActive=true`.
4. Saída de teste: em AVD descartável, usar
   `adb shell dpm remove-active-admin org.zelo.app/.ZeloDeviceAdminReceiver`
   (Android pode exigir `--user 0`). Confirmar que o owner desapareceu com
   `dpm list-owners` e que o app abre normalmente. Se a versão/API não permitir
   remover, apagar/recriar o AVD; não declarar recuperação comprovada.
5. Recriar AVD e repetir diagnóstico sem provisionar: esperado
   `isDeviceOwner=false`; confirmar app continua abrindo.

Não existe caminho de UI para provisionar ou remover gestão neste escopo. A
remoção de administrador ativo não deve ser presumida equivalente a
desprovisionamento de Device Owner em produção. Remoção de DO em produção,
reboot, atualização e falha parcial seguem pendentes para tasks de política/
recuperação; não habilitar quiosque ou restrições com base nesta prova.

## Resultado desta entrega

**Não executado.** Neste ambiente `ANDROID_HOME` não está definido e não há
AVD/SDK API 35 configurado; portanto Z003 ainda não tem evidência empírica de
propriedade ou saída. O roteiro acima é documentação, não prova. Aceite de
prova permanece pendente até execução segura em AVD descartável API 35.
