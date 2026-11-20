# 🌑 ECLIPSE
### Quando a lua some, as lendas acordam.

**Eclipse** é um mod de **RPG dark fantasy** para **Minecraft Forge 1.16.5**. Ele transforma o seu mundo num lugar onde cada noite pode virar um pesadelo: o **Eclipse**, um evento mundial que dura 15 minutos, prende o mundo na escuridão, deixa os monstros muito mais fortes e faz as lendas saírem dos mitos para o seu mundo.

Escolha o seu caminho: **sobreviva como humano**, **cace o sobrenatural** ou **abrace a corrupção** e vire vampiro, lobisomem ou o líder de um culto que quer trazer o Eclipse de propósito.

> ⚠️ **Acesso antecipado (alpha).** O mod já tem muita coisa funcionando, mas ainda está em desenvolvimento. A seção **"O que ainda falta"** no final da página lista tudo, sem esconder nada.

<!-- ADICIONE AQUI: um GIF ou screenshot do céu durante o Eclipse -->

---

## 🌘 O Evento Eclipse

O coração do mod. Quando o Eclipse começa:

- O **céu muda** (renderizador de céu próprio) e o relógio do mundo fica preso na noite por **15 minutos**, com tempestade.
- Todo monstro hostil do Overworld ganha **2x de vida**, **2x de dano** e **+30% de velocidade**, e ainda é **duplicado**.
- Os monstros do Eclipse soltam **drops especiais** (e o Saque aumenta a chance).
- Vampiros e lobisomens ficam **50% mais fortes**. Caçadores e Cultistas ficam **30% mais fortes**.
- O **Rasgo Abissal** só fica ativo durante o Eclipse. Fora dele a fenda fica adormecida.

**Como ele começa**
- **Naturalmente**: 1 chance em 28 por noite, só com jogador no mundo.
- Pela habilidade **Ritual do Eclipse** dos Cultistas (consome uma Essência do Eclipse).
- Pelo **ritual do Altar do Abismo**, que só um Cultista no rank máximo consegue realizar.
- Por comando (para teste): `/eclipse event start`.

O Eclipse só existe no **Overworld**. Se um novo começar com um já ativo, ele **renova** a duração.

---

## 🧛 Raças: Humano, Vampiro e Lobisomem

Todo jogador começa **humano**. A afinidade com o sobrenatural (Vampírica ou Lupina, uma sempre sobe quando a outra desce) cresce conforme você joga. Com **50% de afinidade** e depois de **entrar no Abismo**, a transformação começa e leva cerca de **5 dias do Minecraft**. Quem passa o tempo todo dentro do Abismo ganha a conquista **"O Corrompido"**.

| | Vampiro | Lobisomem |
|---|---|---|
| **Ranks** | Newborn → Vampire → Lord → Duke → Vampire King | Cub → Werewolf → Glabro → Hispo → Alpha |
| **Habilidades** | 16 | 15 |
| **Exemplos** | Presas Vampíricas, Passo Sombrio, Forma de Névoa, Hipnose, Flecha de Sangue, Senhor do Sangue | Investida, Rugido Intimidador, Fúria Lunar, Pele de Ferro, Forma Alfa |

Cada raça tem **12 níveis raciais**.

**Como funcionam algumas habilidades**

- **Forma de Névoa**: por 5 segundos você **atravessa blocos e criaturas**, não recebe dano e causa **2,5 de dano** em quem atravessar.
- **Regeneração Sanguínea e Superior**: ao **beber sangue**, sua regeneração natural fica **2x** (Sanguínea) ou **4x** (Superior) mais rápida por **15 segundos**.
- **Instinto Bestial**: você **percebe as criaturas próximas** até 16 blocos, mesmo através de paredes: uma marca vermelha para as hostis e verde para as demais. Só você vê.
- **Salto Predatório**: o salto não machuca na queda e causa dano em área ao aterrissar.
- **Resistência**: toda habilidade que dá "resistência Nx" funciona como **redução direta de dano**. Você recebe **1/N do dano** (resistência 2x = metade). Somando várias fontes, o dano nunca fica abaixo de 15% do original.

## ⚔️ Facções: Caçadores e Cultistas

Duas facções com ideias opostas, cada uma com **13 habilidades**, rank próprio, reputação e missões.

### Caçadores
Precisam ser humanos. Ranks: Recruta → Soldado → Exorcista → Mestre → Grão-Mestre.
Usam prata, água benta e a **Insígnia de Caçador** (uma mochila de 7 espaços só para itens de caçador).

- **Marca do Caçador**: marca o alvo com Fraqueza e Lentidão por 30s e o deixa brilhando. Seus golpes causam **dano extra** nele.
- **Armadilhas**: atraem as criaturas e as seguram com lentidão extrema. A **Armadilha de Prata** é mais forte: segura por mais tempo, aplica Fraqueza e causa dano de prata.
- **Mestre Caçador**: **+1 de dano** contra sobrenaturais, **+1 de eficiência de prata** e as marcas duram **2x mais**.
- Também: Golpe Preciso, Munição Especial, Ritual de Contenção, Arsenal do Exterminador.

### Cultistas
Ranks: Iniciado → Cultista → Bispo → Arcebispo → Líder.
Sacrifícios, Corrupção Controlada, Pacto Abissal, invocações, rituais em círculos de giz e a **Máscara de Cultista**. No topo da árvore está o **Ritual do Eclipse**. Quase tudo gasta **Corrupção**.

- **Invocações aliadas**: os zumbis e os Golens de Ferro invocados **lutam por você**: não te atacam e escolhem os inimigos ao seu redor.
- **Sussurros do Abismo**: faz brilhar as criaturas sobrenaturais num raio de 24 blocos.
- **Pequeno Ritual** e **Ritual Maior**: o menor cura você e dá Regeneração; o maior cura e fortalece **todos os jogadores em 8 blocos**.
- **Voz do Abismo**: criaturas abissais próximas (que não sejam chefes) **obedecem você** por 15 segundos.
- **Conhecimento Proibido**, **Olho do Abismo** e **Marca do Culto**: identificam criaturas sobrenaturais ao mirar, enxergam-nas através de paredes (com Visão Noturna) e fazem as criaturas abissais deixarem de te caçar, a menos que você as ataque.

> Habilidade que não puder ser usada (sem alvo, sem corrupção suficiente, fora de hora) **não gasta energia nem recarga**, e avisa na barra de ação.

## 🎮 Controles: as 5 teclas de habilidade

| Tecla padrão | O que faz |
|---|---|
| **G** (tecla 1) | **Fixa**: a habilidade-assinatura da sua raça ou facção. Vampiro = Presas Vampíricas, Lobisomem = Investida, Caçador = Golpe Preciso, Cultista = Sacrifício. Troca sozinha se você mudar de raça. |
| **H, J, V, B** (teclas 2 a 5) | **Atribuíveis**: já vêm com um padrão por raça/facção e você troca como quiser. |

**Como trocar:** abra a **Árvore de Habilidades**, passe o mouse sobre uma habilidade **ativa já desbloqueada** e aperte **2, 3, 4 ou 5**. **Delete** ou **Backspace** desfaz. Cada habilidade ocupa uma tecla só. Um número dourado no canto do ícone mostra qual tecla dispara a habilidade. Todas as teclas podem ser mudadas em **Opções > Controles**.

## 📊 Sistema de RPG

A tela de Status do jogador virou uma ficha de personagem de verdade:

- **Atributos distribuíveis**: Força, Defesa, Velocidade, Constituição e Energia, ligados aos atributos reais do Minecraft.
- **XP e nível**, mais nível racial e nível de facção.
- **Dois recursos**: **Energia** (usada nas habilidades) e **Corrupção** (poder perigoso), com conversão entre eles.
- **Afinidade** com raças e **reputação** com facções.
- **Árvore de habilidades** com **57 habilidades** ativas e passivas, cada uma com **ícone próprio**.
- **Grimório do Eclipse**: o livro-guia que entrega e aceita missões e lista os rituais.

---

## 👹 Bestiário: 14 criaturas das lendas

Monstros inspirados em **folclore e mitologias do mundo todo**, com IA e animações próprias.

**Overworld**
- **Saci Corrompido** (folclore brasileiro): chega perto de você, rouba o item da sua **mão principal** e foge. Enquanto ele estiver vivo com o item, você perde **1 coração por segundo**. Mate-o para recuperar.
- **Corpo-Seco** (folclore brasileiro): combatente brutal das secas e desertos.
- **Mapinguari** (folclore brasileiro): mini-boss. Não nasce naturalmente: depois de muitas mortes, ele pode aparecer. Pisada em área e grito venenoso que atravessa paredes.
- **Wendigo** (mitologia algonquina): elite que nunca foge, com **5 estágios de fúria** conforme a vida do alvo. Some no modo Pacífico.
- **Ghoulin da Névoa**: morto-vivo das florestas, com chance de veneno.
- **Espectro da Floresta**: flutua e solta um grito em área, depois de uma preparação visível.
- **Cão de Chofre**: caça em matilha, imune a fogo, e chama os outros cães da região.
- **Fantasma**: voa atravessando paredes, invisível em partes, e é fraco contra **prata**.

**Abismo (outra dimensão)**
- **Mão Abissal**: imóvel. Se você chegar a até 3 blocos, ela **puxa você para perto e o imobiliza** por 4 segundos.
- **Parasita de Éter**: voa e se fixa no seu peito ou ombros (até 3 por jogador), drenando vida. **Acerte-o** para soltá-lo.
- **Verme de Sangue**: fica enterrado, emerge de surpresa e causa sangramento.
- **Carniçal das Cinzas**: não enxerga, caça **só pelo som**. Fique parado e ele te perde.
- **Diabrete de Brasas**: rápido, ateia fogo.
- **Vazio Observador**: voa a distância e dispara **lasers instantâneos**. Uma parede no caminho bloqueia o tiro.

**NPCs**: **Caçador** e **Cultista**, com sistema de diálogo e opções.

---

## 🕳️ O Abismo

Uma dimensão própria, com céu fechado, cavernas, **minérios exclusivos** e criaturas que só existem lá. A entrada é o **Rasgo Abissal**, uma moldura de obsidiana chorosa que aparece na superfície do mundo comum e **só se abre durante o Eclipse**.

## 🔮 Rituais e Altares

Rituais de verdade, feitos em **círculos de giz** de três tamanhos, com ingredientes, requisitos e efeitos:

- **Altar**, **Altar de Sangue**, **Altar Lunar** e **Núcleo do Altar do Abismo**.
- **14 rituais**, entre eles: Canalizar Poder, Carga de Cristal Abissal, Iniciação do Culto, Sacrifício de Lobo, Oferenda de Ossos, Libação de Sangue, Consagração do Ídolo, Destilação de Essência, Fusão de Fragmentos, Ascensão do Cristal, Pacto de Sangue e o **Ritual do Eclipse**.
- Cadeia de materiais do Eclipse: **Fragmento → Cristal → Relíquia**.

## 🗺️ Estruturas

**Rasgo Abissal**, **Ruínas Abissais** (subterrâneas), **Santuário Abissal**, **Acampamento de Caçadores**, **Cabana do Lobisomem**, **Cemitério** e **Altar de Sangue**.

## 📜 Missões

**19 missões** de caça, sacrifício e extermínio, entre elas *Primeira Caçada*, *Sede Inicial*, *O Saci Travesso*, *A Matilha de Enxofre*, *O Wendigo Voraz* e *A Queda do Mapinguari*, com recompensas de XP, reputação e entrada nas facções.

## ⛏️ Minérios, armas e itens

- **8 minérios**: Prata, Rubi, Espectum, Lunar, Florium (Overworld) e Tenebrium, Cinderite e Aetherite (Abismo).
- **Prata** para forjar a **Espada de Prata** e a **Adaga de Prata**.
- **Água Benta**, **Essência Lunar**, **Estilhaço do Abismo**, **Garrafa de Sangue de Vampiro**, **Arco Especial do Caçador**, **Armadilha de Caçador**, **Máscara de Cultista**.
- **Madeira Morta** (Deadwood): árvores próprias e blocos de madeira.
- **Tijela de Sangue**: segure uma tigela na mão secundária e a Adaga de Prata na principal. **Agache + botão direito** troca a tigela por uma Tigela de Sangue (custa **3,5 corações** e só funciona **uma vez por noite**), ou **mate um villager com a adaga** para ganhá-la sem limite.
- **46 receitas**, 16 ovos de spawn e tudo traduzido em **inglês e português (BR)**.

## 💬 Comandos

Tudo pode ser testado com **`/eclipse`**: afinidade, corrupção, debug, energia, facção, nível, pontos, quest, raça, reputação, habilidade, transformação e xp. Todos exigem permissão de op (nível 2).

- **`/eclipse event start`**: dispara o Eclipse no Overworld (se já houver um, renova a duração).
- **`/eclipse event stop`**: encerra o Eclipse e restaura o clima de antes.
- **`/eclipse event status`**: mostra se há Eclipse ativo e quanto tempo falta.
- **`/eclipsenpc`**: controla o diálogo dos NPCs.

---

## 🚧 O que ainda falta (transparência total)

O mod está em alpha. Isto é o que ainda está **incompleto ou provisório**:

**Itens que existem mas ainda não se consegue obter**
- **Ferramentas e armaduras** dos 7 minérios temáticos (Aetherite, Cinderite, Espectum, Florium, Lunar, Rubi e Tenebrium), **elixires** e **talismãs** já existem como itens, mas **ainda não têm receita nem drop**: só pelo modo criativo. Só a Espada de Prata tem receita.
- A **Garrafa de Sangue de Vampiro** também ainda não tem como ser obtida no survival. Enquanto isso, a Regeneração Sanguínea e a Superior não ativam fora do criativo.
- A **muda de Madeira Morta** ainda não tem item, e a Madeira Morta não tem folhas.
- Os **lingotes** dos minérios temáticos não entram em nenhuma receita, e os itens dropados por mobs (língua do Mapinguari, chifre do Wendigo, asa de morcego, presas e coração de vampiro...) não têm uso por enquanto.

**Habilidades com efeito parcial**
- *Passo Sombrio*: a investida não atravessa blocos (é só um impulso).
- *Fome de Sangue*: sem o custo de fome vampírica.
- *Senhor do Sangue* e *Ascensão Vampírica*: sem a regeneração aumentada (3x e 5x).
- *Velocidade Sobrenatural*: faltam o salto e a velocidade de ataque.
- *Transformação Parcial*: falta o sangramento das garras.
- *Forma Alfa*: faltam os ataques especiais e o rugido aprimorado, e a duração é provisória.
- *Predador Alfa*: faltam os sentidos e o bônus contra criaturas mais fracas.
- *Fúria Lunar*: a duração ainda não foi definida.
- *Arsenal do Exterminador*: faltam os bônus de prata, de munição e contra sobrenaturais.
- *Preparação Alquímica*: a receita de Água Benta ainda é livre para qualquer jogador.

**Balanceamento provisório**: os valores de dano e duração do Golpe Preciso, da Marca do Caçador (+25% de dano no alvo marcado), da Armadilha de Prata, da Água Benta, da Essência Lunar, da Máscara de Cultista, da Adaga e Espada de Prata (usam a base do diamante) e dos drops do Eclipse ainda vão ser ajustados. O mesmo vale para os **custos, alcances e durações** de Sussurros do Abismo, Pequeno Ritual, Ritual Maior e Voz do Abismo, para o **teto de 85% de redução de dano** e para os **padrões das teclas 2 a 5**.

**Versões provisórias**: *Conhecimento Proibido*, *Olho do Abismo* e *Marca do Culto* estão em desenvolvimento. A *Forma de Névoa* funciona colocando você em modo espectador pelos 5 segundos.

**Áudio e polimento**
- **Quase não há sons próprios**: os mobs usam som genérico ou nenhum.
- Só **2 conquistas** (a raiz e "O Corrompido").
- O Abismo tem **um único bioma**.
- Faltam logo e imagens oficiais do mod, e alguns textos de interface ainda estão misturados entre português e inglês.
- Missões ainda não têm objetivos de coordenada ou de uso de item.
- Só 2 raças além do humano e 2 facções.

**Compatibilidade**: só testado em **Forge 1.16.5**. Como todo mod grande em alpha, **faça backup do mundo** e **relate bugs** pelo link de issues.

---

## ❓ Perguntas

**Funciona em servidor?** O mod usa sincronização de rede, mas o foco do teste é singleplayer. Relate o que encontrar.
**Preciso de outros mods?** Só do Forge 1.16.5 (36.x ou superior).
**Posso usar em modpack?** Fale com o autor primeiro.
**Como começo?** Pegue o **Grimório do Eclipse**: ele mostra missões, rituais e o caminho de cada facção.
**Como uso as habilidades?** Pelas **5 teclas de habilidade**. Veja a seção **Controles**.

## 👤 Créditos

Criado por **SoldierSkull**. Feedback, sugestões de criaturas e ideias de mitologias são muito bem-vindos.