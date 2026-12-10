<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:4a98fa82d55a643ba18a84f1529993f417a569a0d83dd356556d4dd5007589e0 -->

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:ee475ec3d82edc970da66ab1b166b43c30761b27e9874c32c7a8ccfe7a67c4b4 -->

# Moto Client 1.7 — Minecraft Java 1.18.2

Mod Fabric para mundos locais e servidores próprios. O menu inclui 33 poderes inspirados em astronomia e animes.

## Instalação

1. Configure Minecraft Java **1.18.2**, **Fabric Loader 0.14.25 ou mais recente** e Java 17 no launcher.
2. Coloque `MotoClient-1.18.2-v1.7.0.jar` e `fabric-api-0.77.0-1.18.2.jar` na pasta `mods` do perfil. No Android, configure botões virtuais para **B**, **Z**, **V** e **N**.
3. Em servidores dedicados, instale a mesma versão do Moto Client e a Fabric API também no servidor. O dono do mundo local e operadores podem usar esses recursos.

## Controles

- **B** abre o menu; **Z** duplica a pilha na mão. O excedente vai para o inventário ou é deixado no chão.
- **V** abre os poderes; use as setas para mudar de página. Toque no poder para ativá-lo; **N** repete o último escolhido. O servidor aplica a recarga indicada no botão.
- Os perfis de FPS salvam as configurações gráficas. Os indicadores de FPS, coordenadas e durabilidade podem ser desligados.

## Novas técnicas de anime

- **Star Platinum**: golpe concentrado de curto alcance.
- **Getsuga Tensho**: onda em linha; exige uma espada na mão.
- **Senbonzakura**: dano em área; exige uma espada na mão.
- **Rasengan**: impacto de curto alcance. **Chidori**: impacto e impulso para a frente.
- **Kamehameha**: feixe em linha. **Kaioken**: força e velocidade temporárias; pode custar meio coração, mas esse custo não é aplicado com um coração ou menos.
- **Vazio Infinito**: lentidão e fraqueza em monstros próximos. **Black Flash**: golpe concentrado de curto alcance.
- **Gomu Gomu Pistol**: golpe com maior alcance. **Gear Second**: velocidade temporária.
- **One For All**: força, velocidade e salto temporários.
- **Shinra Tensei** repele monstros; **Roxo Vazio** dispara um feixe.
- **Amaterasu** e **Punho de Fogo** atingem e incendeiam monstros; **Era do Gelo** desacelera monstros.
- **Susanoo** dá resistência e absorção temporárias.

Essas são adaptações para Minecraft, não reproduções completas das obras. Por exemplo, o Spin é uma interação instantânea com partículas de metal, não uma bola física nem a rotação infinita; o Vazio Infinito aplica efeitos, sem interromper o tempo; e os feixes não destroem blocos. Os ataques atingem até os limites indicados no código, somente monstros hostis; não afetam jogadores. Os efeitos usam poucas partículas, mas o desempenho no Moto G14 não foi medido.

## Poderes anteriores

O menu mantém Spin dourado, transmutação, salto lunar, visão estelar, escudo de Saturno, impulso de cometa, pulso solar, estase temporal, força da nebulosa, buraco negro, gravidade zero, eclipse, manto solar, maré de Netuno e chuva de meteoros.

A transmutação altera o bloco mirado a até seis blocos: pedra vira minério de ferro; terra, areia; areia, vidro; cascalho, argila.

## Visionário

Abra **Visionário (itens)** no menu. Digite uma ideia e toque em **Realizar**, ou toque em um resultado do catálogo:

- `quero um diamante`, `me de uma maçã` ou um nome/ID exato de item: entrega uma unidade. Use a lista para escolher entre resultados parecidos.
- `quero uma vaca`, `invocar um zumbi` ou outro nome reconhecido: invoca o mob perto de você. O botão **Mobs** abre o catálogo de criaturas com ovo de invocação, além dos golems de ferro e neve. Alguns nomes comuns em português funcionam mesmo se o jogo estiver em inglês.
- `quero outro de mim` ou o botão **Outro de mim**: cria uma cópia visual com nome, skin disponível e equipamentos mostrados no momento da criação. Ela tenta acompanhar o dono quando há caminho e ele está entre 3 e 16 blocos de distância, mas não é outro jogador e não copia o inventário. As roupas mostradas não geram itens ao morrer. A skin pode usar o visual padrão quando o dono não está conectado. Não há limite fixo de cópias. Precisa haver espaço livre para criar cada clone; muitas entidades podem reduzir o desempenho.
- `dia`, `noite`, `chuva`, `sol` e `curar` realizam as ações correspondentes. Essas ações alteram o mundo ou recuperam a sua vida.
- `saciar` ou `tirar fome` enche a fome; `purificar` remove efeitos negativos e apaga fogo; `consertar item` repara o item danificado na mão principal.

O Visionário reconhece frases e nomes limitados; não interpreta todo pensamento. Os pedidos usam mensagens do mod, sem comandos. Servidores sem a mesma versão do mod não aceitam os novos pedidos. A duplicação, os poderes, as cópias, os itens e os mobs ficam disponíveis ao dono do mundo local e aos operadores em servidores com o mod.

## Ordens para clones

No Visionário, toque em **Ordens** ou digite uma frase como `coletar diamante` e toque em **Realizar**. Cada nova missão vai para o clone disponível mais próximo, entre os seus clones a até 24 blocos. Você pode dar tarefas diferentes a vários clones.

| Ordem | O que o clone faz |
| --- | --- |
| `coletar diamante` | Busca a pilha de diamantes mais próxima que já esteja no chão. Sem alvo, busca qualquer item. |
| `varrer diamante` | Recolhe até oito pilhas de diamantes no chão, em até 24 blocos do ponto da ordem, e as entrega nesse ponto. Sem alvo, recolhe qualquer item. |
| `minerar pedra` | Vai até uma pedra próxima e minera um bloco. Sem alvo, usa o bloco mirado. A busca alcança até 12 blocos. Segure a ferramenta adequada quando o bloco exigir uma; ela recebe o desgaste em sobrevivência. |
| `caçar zumbi` | Persegue e ataca um zumbi próximo. Sem alvo, procura qualquer monstro hostil. |
| `proteger` | Acompanha você e ataca monstros próximos por cerca de 30 segundos. |
| `seguir` / `esperar` | Faz um clone disponível acompanhar você ou ficar parado. |
| `voltar` / `dispensar` | Chama os clones próximos de volta ou remove os clones próximos. |

Ao terminar uma missão, o clone volta ao ponto onde **você deu a ordem**, mesmo que você saia de lá. Ele deixa a carga nesse ponto e espera por outra tarefa. Se perder o alvo ou não encontrar um caminho, a missão termina após um prazo e o clone tenta retornar; se o caminho de volta também ficar bloqueado, ele deixa a carga onde parou. Missões e carga são salvas com os clones. Os clones operam em áreas carregadas e precisam estar na mesma dimensão que o dono.

## Compilação

No diretório `minecraft-client`, com JDK 17, execute `./gradlew build`. O arquivo é criado em `build/libs/`.

<!-- /coderabbit-ai-generated:v1 -->


<!-- /coderabbit-ai-generated:v1 -->