# TRPD7 Client (Fabric 1.21.1)

## Gerar o TRPD7.jar
Opcao A (local): JDK 21 + Gradle 8.8 -> `gradle build` -> `build/libs/TRPD7-0.2.0.jar`
Opcao B (sem instalar nada): suba a pasta para um repositorio no GitHub; a Action "Build TRPD7" gera o jar em Artifacts.
Instalacao: coloque o jar + Fabric API (0.102.0+1.21.1) em `.minecraft/mods` com Fabric Loader 0.16.x.

## Uso
RIGHT SHIFT abre a GUI. Clique esquerdo no card = liga/desliga. Clique direito (ou icone de engrenagem) = settings do modulo (clique direito num slider = reset).
Edit HUD = arrastar modulos. Profiles salvos em `config/luxury/profiles.json`.

## Modulos e como funcionam
| Modulo | Implementacao |
|---|---|
| Clicks / Combo | mixins MinecraftClient.doAttack/doItemUse e ClientPlayerInteractionManager.attackEntity |
| Target HUD | novo: avatar, vida animada, distancia, fade+slide; settings de escala/opacidade/cor |
| Target Render | esfera translucida (WorldRenderEvents.LAST), so visual, raio/cor/alpha/pulso/atraves de paredes |
| Custom Totems | custom_model_data + overrides em assets/minecraft/models/item/totem_of_undying.json; vale na mao, inventario e animacao de pop |
| Totem Pops | cor das particulas (mixin TotemParticle) |
| 3D Swords | 9 modelos gerados por tools/gen_assets.py; troca por custom_model_data; preview girando na GUI |
| View Model | mixin HeldItemRenderer (posicao/escala) + LivingEntity.getHandSwingDuration (velocidade do swing) |
| Motion Blur | post-effect shader luxury:motion_blur |
| Time Changer | mixin ClientWorld.Properties.getTimeOfDay |
| Drop Prevention | mixins ClientPlayerEntity.dropSelectedItem + clickSlot (ALT libera) |
| Scoreboard | mixin InGameHud.renderScoreboardSidebar (esconder/escala/offset) |

Para trocar a orientacao das espadas: altere `ROT` em tools/gen_assets.py e rode `python3 tools/gen_assets.py`.

## Ainda NAO implementado (honestidade)
Now Playing, Waypoint, totems 3D (aba 3D desativada), botoes First/Third person do preview, redesign completo da ClickGUI (cantos arredondados/animacoes), logo em imagem.

## Otimizacao (v0.2.1)
- Zero trabalho por frame para modulos desligados; modulos ligados ficam num array (`Modules.active`).
- Estado/posicao/settings ficam em campos (nada de HashMap + concatenacao de String por frame). O Config so e relido quando o usuario muda algo.
- Textos do HUD (FPS, CPS, coordenadas, ping, totems...) sao montados no tick (20x/s) e so desenhados por frame; `String.format` saiu do loop de render.
- Config salva no disco com debounce (5 s e ao fechar o jogo), nao a cada arrasto de slider.
- ModelSwap (totems/espadas) usa ItemStack em cache e ids pre-calculados: nenhuma copia por chamada.
- Target Render: sem alocacao por quad e com LOD (metade dos quads acima de 20 blocos). Motion Blur so atualiza o uniform quando a forca muda.
- HUD some junto com F1; a GUI cacheia a lista filtrada.
- Modulo **FPS Boost** (UTILITY): descarta particulas distantes e uma porcentagem das restantes (pops de totem sempre aparecem) e para de renderizar entidades (exceto jogadores) alem da distancia escolhida.
- Custos que continuam: Motion Blur (3 passes em tela cheia) e Inventory HUD (27 itens por frame): deixe desligados se quiser FPS maximo.
- Para ganho grande de FPS do jogo em si, use junto com Sodium + Lithium + Iris (opcional) — este client nao conflita com eles.
