<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:ff6914f53869b77be1d6d2236bbb0470357bee2316adc0e32d27859d655e694c -->

# Moto Client 1.3 para Minecraft Java 1.18.2

Mod Fabric para mundos locais e servidores próprios.

## Instalação

1. Configure Minecraft Java **1.18.2**, **Fabric Loader 0.14.25 ou mais recente** e Java 17 no launcher.
2. Coloque `MotoClient-1.18.2-v1.3.0.jar` e a Fabric API `fabric-api-0.77.0-1.18.2.jar` na pasta `mods` do perfil. No Android, configure botões virtuais para **B**, **Z**, **V** e **N**.
3. Em servidores dedicados, instale a mesma versão do Moto Client e a Fabric API também no servidor. Os pedidos são aceitos para o dono do mundo local ou operadores.

## Controles e recursos

- **B** abre o menu; **Z** duplica a pilha na mão. O excedente vai para o inventário ou é deixado no chão.
- **V** abre os poderes; use as setas para navegar entre páginas. Toque no poder para ativá-lo; **N** repete o último poder escolhido na sessão. O servidor aplica uma recarga para cada poder.
- Os perfis de FPS alteram e salvam as configurações gráficas. Indicadores de FPS, coordenadas e durabilidade podem ser ligados ou desligados.
- O catálogo de blocos lista os que possuem item. Regras do jogo ainda limitam o uso de blocos especiais.

## Novos poderes

- **Buraco negro**: atrai até 12 monstros num raio de 8 blocos; recarga de 20 segundos.
- **Gravidade zero**: faz até 12 monstros flutuar por 3 segundos e aplica queda lenta; recarga de 25 segundos.
- **Eclipse**: invisibilidade e visão noturna por 20 segundos; recarga de 35 segundos.
- **Manto solar**: absorção e resistência a fogo por 20 segundos; recarga de 40 segundos.
- **Maré de Netuno**: respiração e velocidade na água por 30 segundos; recarga de 40 segundos.
- **Chuva de meteoros**: atinge até 12 monstros próximos do ponto mirado, até 12 blocos de distância; recarga de 25 segundos.

Os ataques afetam monstros hostis, não jogadores, e não destroem blocos. O jogo ainda pode mostrar armadura quando o personagem está invisível.

## Outros poderes

- **Spin dourado**: cria uma espiral e atinge o monstro mais próximo na direção da câmera, a até 12 blocos.
- **Transmutar matéria**: mire até 6 blocos em pedra para criar minério de ferro, terra para areia, areia para vidro ou cascalho para argila. O bloco escolhido é alterado no mundo.
- **Estase temporal**: desacelera até 12 monstros a 8 blocos por 6 segundos.
- **Força da nebulosa**: velocidade e regeneração por 12 segundos.
- Também há salto lunar, visão estelar, escudo de Saturno, impulso de cometa e pulso solar.

## Visionário

No menu **Visionário (itens)**, digite o nome ou ID de um item do Minecraft e toque no resultado para o servidor criar uma unidade. Para realizar uma ideia, digite exatamente `dia`, `noite`, `chuva`, `sol` ou `curar` e toque em **Realizar**. Dia, noite e clima alteram o mundo; curar recupera sua vida. A lista de ideias é limitada a essas opções e a itens do jogo.

Os pedidos usam mensagens do mod, sem comandos. Servidores sem o mod não os aceitam.

## Compilação

No diretório `minecraft-client`, com JDK 17, execute `./gradlew build`. O arquivo é criado em `build/libs/`. O desempenho no Moto G14 não foi medido.


<!-- /coderabbit-ai-generated:v1 -->