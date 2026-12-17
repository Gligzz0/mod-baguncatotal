# Bagunça Total (mod Fabric para Minecraft Java 26.4)

Código-fonte completo. Você precisa do **JDK 25** instalado.

## Compilar
```bash
./gradlew build          # Windows: gradlew.bat build
```
O arquivo para publicar fica em `build/libs/bagunca_total-1.0.0.jar` (NÃO use o `-sources.jar`).

Sem Java 25? Suba esta pasta num repositório do GitHub: o workflow em `.github/workflows/build.yml`
compila sozinho e deixa o `.jar` em *Actions → build → Artifacts*.

## Testar no jogo
```bash
./gradlew runClient
```

## Publicar no Modrinth
1. Em modrinth.com: **Create → Project**. Tipo: *Mod*. Nome: `Bagunça Total`, slug à sua escolha.
2. Resumo (uma linha): "Varinha do Caos, caixas misteriosas, gelatina pula-pula, bloco disco e comidas brasileiras com poderes."
3. Descrição: cole o conteúdo de `MODRINTH.md`.
4. Ícone: `src/main/resources/assets/bagunca_total/icon.png`. Licença: MIT.
5. Ambiente: **Client and server** (necessário nos dois).
6. Em **Versions → Create version**: envie o `.jar`, versão `1.0.0`, loader **Fabric**, jogo **26.4**,
   dependência **Fabric API** marcada como *Required*.
7. Envie o projeto para revisão (a moderação do Modrinth leva alguns dias).

## Dimensão e boss
- Dimensão: `src/main/resources/data/bagunca_total/dimension/reino_da_festa.json` (mundo plano, bioma e camadas editáveis). Viagem em `ReinoDaFesta.java`.
- Boss: `ReiPalhacoBoss.java` (vida, ataques, fases e recompensas). Ele usa o zumbi do jogo, por isso não precisa de renderer próprio.
- Dê `/give @s bagunca_total:bilhete_dourado` e `/give @s bagunca_total:nariz_de_palhaco` para testar rápido.

## Mexer no mod
- Texturas, receitas, traduções: edite `tools/gerar_assets.py` e rode `python3 tools/gerar_assets.py`.
- Efeitos da varinha: `ChaosWandItem.java`. Resultados da caixa: `MysteryBox.java`.
- Ao mudar a quantidade de efeitos/resultados, atualize também as mensagens no script de assets.
