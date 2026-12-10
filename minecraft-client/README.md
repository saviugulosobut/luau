<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:4e08e6f399d9588e5e4edd2bb4403115f320a2ec7e4158d08e16153094e00faf -->

# Moto Client 1.4 — Minecraft Java 1.18.2

Mod Fabric para mundos locais e servidores próprios. O menu inclui 27 poderes inspirados em astronomia e animes.

## Instalação

1. Configure Minecraft Java **1.18.2**, **Fabric Loader 0.14.25 ou mais recente** e Java 17 no launcher.
2. Coloque `MotoClient-1.18.2-v1.4.0.jar` e `fabric-api-0.77.0-1.18.2.jar` na pasta `mods` do perfil. No Android, configure botões virtuais para **B**, **Z**, **V** e **N**.
3. Em servidores dedicados, instale a mesma versão do Moto Client e a Fabric API também no servidor. O dono do mundo local e operadores podem usar esses recursos.

## Controles

- **B** abre o menu; **Z** duplica a pilha na mão. O excedente vai para o inventário ou é deixado no chão.
- **V** abre os poderes; use as setas para mudar de página. Toque no poder para ativá-lo; **N** repete o último escolhido. O servidor aplica a recarga indicada no botão.
- Os perfis de FPS salvam as configurações gráficas. Os indicadores de FPS, coordenadas e durabilidade podem ser desligados.

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:10cdbccad51df8f464f347386bab8ed6d2c38c9724518b326c66d08fdc77f0d7 -->

## Novas técnicas de anime

- **Star Platinum**: golpe concentrado de curto alcance.
- **Getsuga Tensho**: onda em linha; exige uma espada na mão.
- **Senbonzakura**: dano em área; exige uma espada na mão.
- **Rasengan**: impacto de curto alcance. **Chidori**: impacto e impulso para a frente.
- **Kamehameha**: feixe em linha. **Kaioken**: força e velocidade temporárias; pode custar meio coração, mas esse custo não é aplicado com um coração ou menos.
- **Vazio Infinito**: lentidão e fraqueza em monstros próximos. **Black Flash**: golpe concentrado de curto alcance.
- **Gomu Gomu Pistol**: golpe com maior alcance. **Gear Second**: velocidade temporária.
- **One For All**: força, velocidade e salto temporários.

Essas são adaptações para Minecraft, não reproduções completas das obras. Por exemplo, o Spin é uma interação instantânea com partículas de metal, não uma bola física nem a rotação infinita; o Vazio Infinito aplica efeitos, sem interromper o tempo; e os feixes não destroem blocos. Os ataques atingem até os limites indicados no código, somente monstros hostis; não afetam jogadores. Os efeitos usam poucas partículas, mas o desempenho no Moto G14 não foi medido.



<!-- /coderabbit-ai-generated:v1 -->## Poderes anteriores

O menu mantém Spin dourado, transmutação, salto lunar, visão estelar, escudo de Saturno, impulso de cometa, pulso solar, estase temporal, força da nebulosa, buraco negro, gravidade zero, eclipse, manto solar, maré de Netuno e chuva de meteoros.

A transmutação altera o bloco mirado a até seis blocos: pedra vira minério de ferro; terra, areia; areia, vidro; cascalho, argila.

## Visionário

No menu **Visionário (itens)**, pesquise o nome ou ID de um item e toque no resultado para solicitar uma unidade. Prefixos curtos como `quero` e `imagino um` são reconhecidos. Para ideias, escreva `dia`, `noite`, `chuva`, `sol` ou `curar` — por exemplo, `quero chuva` — e toque em **Realizar**. Dia, noite e clima alteram o mundo; curar recupera sua vida.

O Visionário é uma adaptação limitada a itens do Minecraft e a essas cinco ações; não interpreta qualquer pensamento ou frase. As funções usam mensagens do mod, sem comandos. Servidores sem o mod não aceitam os pedidos.

## Compilação

No diretório `minecraft-client`, com JDK 17, execute `./gradlew build`. O arquivo é criado em `build/libs/`.


<!-- /coderabbit-ai-generated:v1 -->