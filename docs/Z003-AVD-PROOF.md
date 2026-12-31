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
APK debug instalado com `adb -t`; `adb` apontando para esse AVD; nenhuma chamada
de emergência. Não usar dispositivo pessoal.

1. Verificar API do dispositivo:
   `adb -s emulator-5580 shell getprop ro.build.version.sdk`
   deve retornar `35`.
2. Instalar o APK de debug e provisionar somente no AVD limpo (o manifest
   debug usa `android:testOnly=true` para permitir a remoção de teste):
   `adb -s emulator-5580 install -t app/build/outputs/apk/debug/app-debug.apk`
   `adb -s emulator-5580 shell dpm set-device-owner org.zelo.app/.ZeloDeviceAdminReceiver`
3. Verificar `adb -s emulator-5580 shell dpm list-owners`; confirmar
   proprietário e pacote.
4. Saída de teste: em AVD descartável, usar
   `adb -s emulator-5580 shell dpm remove-active-admin --user 0 org.zelo.app/.ZeloDeviceAdminReceiver`.
   Confirmar que o owner desapareceu com `dpm list-owners` e que o app abre
   normalmente. Se a versão/API não permitir remover, apagar/recriar o AVD; não
   declarar recuperação comprovada.
5. Opcionalmente, apagar/recriar o AVD para confirmar estado inicial limpo:
   `adb -s emulator-5580 shell dpm list-owners` retorna `no owners`; confirmar
   app continua abrindo após instalar novamente.

Não existe caminho de UI para provisionar ou remover gestão neste escopo. A
remoção de administrador ativo não deve ser presumida equivalente a
desprovisionamento de Device Owner em produção. Remoção de DO em produção,
reboot, atualização e falha parcial seguem pendentes para tasks de política/
recuperação; não habilitar quiosque ou restrições com base nesta prova.

## Evidência executada (2026-12-30)

Ambiente usado: JDK 17 (`/home/linuxbrew/.linuxbrew/opt/openjdk@17`), SDK
`/home/rsotero/Android/Sdk`, AVD `zelo-z001-api35` isolado em
`/home/rsotero/Android/avd-z001`, serial `emulator-5580`. O AVD foi iniciado
com `-wipe-data`; `adb shell getprop ro.build.version.sdk` retornou `35`;
`pm list users` mostrou somente user 0 e `dumpsys account` mostrou `Accounts: 0`.

Validações executadas:

```text
./gradlew :app:assembleDebug :app:assembleRelease
BUILD SUCCESSFUL

adb -s emulator-5580 install -t app/build/outputs/apk/debug/app-debug.apk
Performing Streamed Install
Success

adb -s emulator-5580 shell dpm set-device-owner org.zelo.app/.ZeloDeviceAdminReceiver
Success: Device owner set to package org.zelo.app/.ZeloDeviceAdminReceiver
Active admin set to component org.zelo.app/.ZeloDeviceAdminReceiver

adb -s emulator-5580 shell dpm list-owners
1 owner:
User  0: admin=org.zelo.app/.ZeloDeviceAdminReceiver,DeviceOwner,Affiliated

adb -s emulator-5580 shell dpm remove-active-admin --user 0 org.zelo.app/.ZeloDeviceAdminReceiver
Success: Admin removed ComponentInfo{org.zelo.app/org.zelo.app.ZeloDeviceAdminReceiver}

adb -s emulator-5580 shell dpm list-owners
no owners

adb -s emulator-5580 shell am start -n org.zelo.app/.MainActivity
Starting: Intent { cmp=org.zelo.app/.MainActivity }
```

Build release também concluiu; o artefato release foi inspecionado e não é
`testOnly` (`aapt dump xmltree`: debug `android:testOnly=0xffffffff`,
release `android:testOnly=0x0`). Após a remoção, `pidof org.zelo.app` retornou
PID `3918` e `dumpsys activity activities` mostrou `MainActivity` como
`topResumedActivity`. O primeiro teste de remoção antes dessa configuração falhou com
`SecurityException: Attempt to remove non-test admin`; isso motivou tornar
somente o build debug test-only. Após wipe, uma tentativa inicial de instalação/
provisionamento encontrou um receiver já ativo e uma recusa de DPM indicando
contas; `dumpsys account` mostrou zero contas. Após confirmar que o APK debug
atualizado estava instalado com `-t`, uma nova tentativa provisionou e removeu
o owner com sucesso.

## Limites / recuperação não coberta

Isto prova propriedade no AVD e remoção de teste via shell, seguida de abertura
da Activity. `DeviceOwnerDiagnostics.inspect()` compila, mas não há UI/teste
que invoque o método e exiba seus campos; o estado acima foi verificado pelo
`dpm list-owners`, não por leitura da API dentro do processo. A classe observa
somente nome do pacote, estado de Device Owner e estado de administrador ativo;
não infere se a remoção de administrador será permitida. `remove-active-admin`
depende também de o APK ser `testOnly`, como demonstrado pela falha antes dessa
configuração. Não foram
ensaiados reboot, atualização, falha parcial ou remoção de Device Owner de um
APK de produção. `remove-active-admin` só é permitido aqui porque o APK debug
declara `testOnly`; o APK release não oferece saída/retirada de DO e não deve
ser provisionado como proprietário. Não aplicar políticas nem habilitar
quiosque com base nesta prova. Não houve chamadas de emergência nem uso de
dispositivo pessoal.
