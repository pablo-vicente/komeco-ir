# Komeco IR

App Android que substitui o controle remoto de ar-condicionado **Komeco KoS07FC-G2**, usando o emissor infravermelho do celular (testado em um Xiaomi).

## Recursos
- Ligar e desligar
- Temperatura de 17 a 30 °C
- Modos: Frio, Seco, Auto e Ventilar
- Ventilador: Auto, Baixa, Média e Alta
- Extras: Swing, Turbo e Display (comandos que alternam no aparelho)

## Instalar
1. Baixe `KomecoIR.apk` na página de [Releases](../../releases/latest).
2. Abra o arquivo no celular e permita instalar apps de fontes desconhecidas.
3. O Google Play Protect pode avisar que o app não é verificado. Toque em "Instalar mesmo assim".

O celular precisa ter emissor infravermelho. Aponte o topo do celular para o ar-condicionado.

## Protocolo
Usa o protocolo IR **Coolix**, com timings baseados no projeto [IRremoteESP8266](https://github.com/crankyoldgit/IRremoteESP8266). Funcionou no aparelho do autor. Outros modelos Komeco podem usar outro protocolo.

## Limitações
- O app não lê o estado do ar-condicionado. Se Swing, Turbo ou Display saírem de sincronia, toque de novo.
- O app não guarda o estado ao fechar. Reabre em 24 °C, Frio, Auto.
- O modo Calor foi removido, pois o aparelho do autor não o tem.
- O APK é assinado com a chave de debug, só para uso pessoal.

## Compilar
Requer JDK 17, Android SDK 34 e Gradle 8.9. Abra a pasta no Android Studio ou rode `gradle assembleRelease`. O APK sai em `app/build/outputs/apk/release/`.
