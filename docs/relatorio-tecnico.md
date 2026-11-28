# Relatório Técnico — Sistema Solar 3D em OpenGL

**Trabalho A3 — Computação Gráfica e Realidade Virtual**

| | |
|---|---|
| **Instituição** | UNIFACS — Universidade Salvador |
| **Professor** | Enderson Nobre Santos |
| **Integrantes** | Hanspeter Dietiker (RA 1272313332) e Edioelson Júnior A. B. Teixeira (RA 1272318423) |
| **Repositório** | <https://github.com/hanspeterdietiker/computer-graphics-virtual-reality-A3> |
| **Entrega** | 03/12/2026 |

---

## Sumário

1. Introdução
2. Fundamentação
3. Arquitetura
4. Modelos Matemáticos
5. Implementação
6. Resultados
7. Conclusão
8. Referências

---

## 1. Introdução

Este relatório descreve o desenvolvimento de uma aplicação desktop em **Java** que renderiza, em tempo real e em três dimensões, o **Sistema Solar**: o Sol, os oito planetas e a Lua. Cada corpo gira em torno do próprio eixo e descreve sua órbita; o Sol ilumina a cena; os corpos recebem texturas reais; e o usuário navega livremente com uma câmera orbital (rotação, *pan* e *zoom*), podendo focar em qualquer planeta.

O objetivo do trabalho é demonstrar, na prática, os conceitos centrais da disciplina:

| Conceito | Onde aparece no projeto |
|---|---|
| Matrizes de translação, rotação e escala | `Mat4` e a composição hierárquica Sol → planeta → Lua em `CelestialTransforms` e `Renderer` |
| Projeção perspectiva e matriz de visualização | `Mat4.perspective`, `Mat4.lookAt` e `Camera` |
| Primitivas geométricas / malha poligonal | UV-sphere gerada em `SphereMesh`; anel em `RingMesh`; órbitas em `OrbitRing` |
| Loop de renderização, iluminação e texturas | `Renderer.display`, `Lighting` (`GL_LIGHT0`) e `TextureManager` |
| Navegação 3D | `Camera`, `InputController` e `CameraFocus` |

O escopo deixou de fora, de propósito: a escala física real (as distâncias reais tornariam os planetas invisíveis na tela), a física gravitacional entre os corpos (as órbitas são paramétricas) e satélites além da Lua.

O trabalho foi planejado em 22 *tickets* (`SS-01` a `SS-22`), descritos em `docs/escopo-sistema-solar.md`, e implementado de forma incremental: cada ticket virou um *pull request* revisável, com testes automatizados e verificação visual da aplicação rodando.

---

## 2. Fundamentação

### 2.1 Pipeline gráfico e o perfil GL2

O OpenGL transforma vértices do **espaço do objeto** até a **tela** por uma sequência de matrizes:

```
espaço do objeto ──Modelo──> mundo ──Visão──> olho ──Projeção──> recorte ──÷w──> NDC ──viewport──> tela
```

O projeto usa o perfil **GL2** (pipeline fixo do OpenGL 2.1) por motivos didáticos: as pilhas `GL_MODELVIEW` e `GL_PROJECTION`, com `glPushMatrix`/`glPopMatrix`, tornam a hierarquia de transformações explícita no código, sem a necessidade de escrever *shaders*. A geometria, porém, fica na GPU em **VBOs** (*Vertex Buffer Objects*), o que evita reenviar os vértices a cada quadro.

### 2.2 Coordenadas homogêneas

Pontos e direções 3D são representados com quatro componentes, `(x, y, z, w)`. Pontos têm `w = 1` e são afetados por translações; direções têm `w = 0` e não são. Isso permite expressar translação, rotação, escala e projeção como **multiplicação de matrizes 4×4**, e compor várias transformações num único produto. A ordem importa: em `M = A · B`, a transformação `B` é aplicada primeiro ao ponto.

### 2.3 Hierarquia de transformações (grafo de cena)

Num sistema com satélites, a posição de um corpo depende da de seu pai: a Lua orbita a Terra, que orbita o Sol. Isso se modela como uma árvore em que a matriz de modelo de cada nó é o produto das matrizes de seus ancestrais. É essencial separar o que é **herdado** pelos filhos (a translação orbital) do que é **local** ao corpo (rotação própria, inclinação do eixo e escala): a Lua deve acompanhar a translação da Terra, mas não girar junto com ela.

### 2.4 Projeção perspectiva e câmera

A projeção perspectiva faz objetos distantes parecerem menores, mapeando o *frustum* (tronco de pirâmide definido por campo de visão, razão de aspecto e planos `near`/`far`) no cubo normalizado `[-1, 1]³`. A câmera é definida por uma matriz de visão `lookAt`, que leva o mundo para um sistema em que o observador está na origem, olhando para `-z`.

### 2.5 Iluminação local e texturização

No pipeline fixo, a cor de cada vértice é calculada pelo **modelo de Phong** (aqui sem componente especular) e interpolada na face (*Gouraud*):

```
cor = ambiente_global · material + Σ_luzes max(N·L, 0) · difusa_luz · material
```

onde `N` é a normal unitária e `L` a direção até a luz. A **textura** é amostrada por coordenadas `(u, v)` e combinada com a cor iluminada por `GL_MODULATE` (multiplicação). **Mipmaps** (versões reduzidas da imagem) evitam *aliasing* quando o corpo está longe.

### 2.6 Animação independente da taxa de quadros

Para que a simulação ande na mesma velocidade em qualquer máquina, o tempo simulado avança proporcionalmente ao **tempo real decorrido entre quadros** (*delta time*), e não ao número de quadros.

---

## 3. Arquitetura

### 3.1 Tecnologias

| Item | Escolha |
|---|---|
| Linguagem | Java 17 (LTS) |
| Binding OpenGL | JOGL 2.5.0 (`GLCanvas` integrado ao Swing) |
| Perfil OpenGL | GL2 (pipeline fixo + VBO) |
| Build | Maven com Maven Wrapper |
| Testes e cobertura | JUnit 5 e JaCoCo (≥ 80% de linhas em `math` e `modelo`, verificado no build) |
| Integração contínua | GitHub Actions (`mvnw verify` a cada *pull request*) |

### 3.2 Pacotes e responsabilidades

```
br.unifacs.a3.sistemasolar
├── Main                 ponto de entrada: valida o ambiente, lê as flags e abre a janela
├── app/                 Window, InputController, CameraFocus, FrameUpdater
├── render/              Renderer, SphereMesh, MeshData, CelestialTransforms, Lighting,
│                        TextureManager, OrbitRing, RingMesh, StarrySky, Hud, HudStatus,
│                        HudHelp, FpsCounter, Scene, ViewOptions, RenderSettings, FrameController
├── modelo/              CelestialBody, PlanetaryRings, Rgb, SolarSystemCatalog, SimulationClock
├── camera/              Camera
├── math/                Vec3, Mat4
└── exception/           AwtInternalsNotOpenException
```

| Pacote | Responsabilidade |
|---|---|
| `math` | Álgebra linear: vetores (`Vec3`) e matrizes 4×4 *column-major* (`Mat4`). Não depende de OpenGL. |
| `modelo` | Dados e regras da simulação: corpos celestes, catálogo com os valores do Sistema Solar e relógio. Não depende de OpenGL. |
| `camera` | Câmera orbital: matrizes de projeção e visão, rotação, *pan* e *zoom* com limites. |
| `render` | Tudo o que fala com o OpenGL: malhas, transformações por corpo, iluminação, texturas, órbitas, anéis, fundo, HUD e o `GLEventListener`. |
| `app` | Janela Swing, entrada do usuário, foco da câmera e a ordem de atualização de cada quadro. |

As dependências apontam sempre para os pacotes mais "puros" (`app → render → camera/modelo → math`), sem ciclos. Isso permitiu testar toda a matemática e o modelo **sem contexto gráfico**.

### 3.3 Diagrama de classes (simplificado)

```
Main ──> Window ──┬──> GLCanvas + FPSAnimator (60 FPS)
                  │
                  ├──> Renderer (GLEventListener)
                  │       ├──> Scene: CelestialBody (árvore), Camera, SimulationClock, ViewOptions
                  │       ├──> SphereMesh, RingMesh, OrbitRing, StarrySky
                  │       ├──> CelestialTransforms ──> Mat4, Vec3
                  │       ├──> Lighting, TextureManager, Hud
                  │       └──> FrameController  (interface, implementada por FrameUpdater)
                  │
                  └──> FrameUpdater
                          ├──> InputController ──> Camera, SimulationClock, ViewOptions, CameraFocus
                          ├──> SimulationClock
                          └──> CameraFocus ──> Camera, CelestialTransforms

SolarSystemCatalog ──cria──> CelestialBody ──satélites──> CelestialBody
                                           └──anéis──> PlanetaryRings
```

### 3.4 O ciclo de um quadro

O `FPSAnimator` chama `Renderer.display()` 60 vezes por segundo. Cada quadro executa, nesta ordem:

1. **Delta time** — `Renderer.computeDeltaSeconds` mede o tempo real desde o quadro anterior.
2. **Atualização** (`FrameUpdater.update`):
   1. `InputController.applyPending` aplica a entrada acumulada (rotação, *pan*, *zoom*, teclas);
   2. `SimulationClock.advance` avança o tempo simulado;
   3. `CameraFocus.update` move a câmera até o corpo em foco, usando o tempo **já avançado**, para o alvo não ficar um quadro atrasado.
3. **Matrizes da câmera** — projeção e visão carregadas com `glLoadMatrixf`; a luz do Sol é reposicionada.
4. **Desenho** (`Renderer.drawScene`): fundo estrelado → corpos opacos (recursivo) → passada translúcida (órbitas e anéis) → HUD.
5. **Verificação** — `glGetError` é lido e qualquer erro vai para o console.

A entrada do usuário chega na *thread* do AWT, enquanto o desenho acontece na *thread* do animator. Para evitar condição de corrida, o `InputController` apenas **acumula** os eventos (em métodos `synchronized`), e as mudanças em câmera e relógio só são aplicadas no passo 2, dentro da *thread* do OpenGL.

---

## 4. Modelos Matemáticos

Todas as matrizes são armazenadas em `float[16]` **column-major** (o elemento da linha `r` e coluna `c` fica no índice `c·4 + r`), o formato que `glLoadMatrixf`/`glMultMatrixf` esperam (`Mat4.toArray`).

### 4.1 Translação, escala e rotação — `Mat4.translate`, `Mat4.scale`, `Mat4.rotateX/Y/Z`

```
T(tx,ty,tz) = | 1 0 0 tx |     S(sx,sy,sz) = | sx 0  0  0 |     R_y(θ) = |  cos θ  0  sin θ  0 |
              | 0 1 0 ty |                   | 0  sy 0  0 |              |  0      1  0      0 |
              | 0 0 1 tz |                   | 0  0  sz 0 |              | -sin θ  0  cos θ  0 |
              | 0 0 0 1  |                   | 0  0  0  1 |              |  0      0  0      1 |
```

`R_x` e `R_z` seguem a mesma forma, nos planos `yz` e `xy`. Os ângulos são recebidos em graus. O produto `A·B` (`Mat4.multiply`) aplica `B` primeiro; `transformPoint` usa `w = 1` (com divisão perspectiva) e `transformDirection` usa `w = 0`.

**Verificação (testes `Mat4Test`):** `R_y(90°)` leva `(1, 0, 0)` em `(0, 0, −1)`; `T(10,0,0)·R_y(90°)` e `R_y(90°)·T(10,0,0)` produzem resultados diferentes, confirmando a ordem de aplicação.

### 4.2 Ângulos em função do tempo — `CelestialBody.orbitalAngle`, `CelestialBody.rotationAngle`

O tempo simulado é medido em **dias**. Para um corpo com período orbital `P_o` (dias) e período de rotação `P_r` (horas):

```
θ_órbita(dias)  = normalizar( 360° · dias / P_o )
θ_rotação(dias) = normalizar( 360° · dias · 24 / P_r )

normalizar(a) = a mod 360, levado para o intervalo [0°, 360°)
```

- Período `0` (o Sol não orbita) resulta em ângulo `0`.
- Períodos **negativos** representam rotação **retrógrada** (Vênus, −5832,5 h, e Urano, −17,24 h) e invertem o sentido naturalmente.
- Os períodos e as inclinações são os **reais** (NASA Planetary Fact Sheet); apenas raios e distâncias foram comprimidos numa escala artística (`SolarSystemCatalog`).
- Na renderização, a rotação usa um **fator visual** de `0,05` (`CelestialTransforms.ROTATION_VISUAL_FACTOR`): a 10 dias/s a Terra daria 10 voltas por segundo, rápido demais para a taxa de quadros (*strobing*).

**Verificação:** a Terra em `dias = 365,26/4` está em 90°; Vênus gira em sentido negativo; o ângulo fica em `[0, 360)` mesmo para `dias = 10¹²` (`CelestialBodyTest`).

### 4.3 Avanço do tempo — `SimulationClock.advance`, `Renderer.computeDeltaSeconds`

```
dt   = min( max( (t_agora − t_anterior) / 10⁹ , 0 ), 0,25 )      [segundos]
dias = dias + dt · diasPorSegundo                                 (se não estiver pausado)
```

O limite de 0,25 s evita "saltos" quando a janela trava (por exemplo, ao arrastá-la). A velocidade padrão é 10 dias/s e as teclas `+`/`−` a dobram ou dividem por dois, dentro de `[0,125; 512]` dias/s.

**Verificação:** 30, 60 e 144 quadros dentro de 1 segundo chegam ao mesmo número de dias (`SimulationClockTest`).

### 4.4 Hierarquia de transformações — `CelestialTransforms.orbit`, `CelestialTransforms.local`, `Renderer.drawBody`

Para cada corpo, com distância orbital `d`, raio `r` e inclinação do eixo `ε`:

```
Órbita (herdada pelos satélites):   O(corpo) = R_y(θ_órbita) · T(d, 0, 0)
Local (só para desenhar o corpo):   L(corpo) = R_z(ε) · R_y(θ_rotação) · S(r)

M_planeta = M_pai · O(planeta) · L(planeta)
M_Lua     = O(Sol) · O(Terra) · O(Lua) · L(Lua)          ← sem L(Terra)
```

No código, `drawBody` empilha `O(corpo)` com `glPushMatrix`/`glMultMatrixf` e, **dentro** dele, empilha `L(corpo)` só para chamar `sphere.draw`, desempilhando-o antes de descer para os satélites. Assim, a Lua herda a translação da Terra, mas não sua rotação, inclinação ou escala.

**Verificação (`CelestialTransformsTest`):**
- todos os planetas orbitam no sentido anti-horário visto de cima: `(p(t) × p(t+1))·ŷ > 0`;
- a distância Terra–Lua é sempre `2,0` e a Lua permanece no plano da órbita;
- o eixo de rotação de Urano forma 97,77° com o eixo `y` ("deitado").

### 4.5 Posição mundial de um corpo — `CelestialTransforms.worldPosition`

Para seguir um corpo com a câmera, sua posição no mundo é calculada na CPU, com a mesma composição usada no desenho (nada é lido da GPU):

```
posição(corpo) = ( O(Sol) · O(c₁) · … · O(corpo) ) · (0, 0, 0, 1)
```

onde `Sol, c₁, …, corpo` é o caminho na árvore até o corpo.

### 4.6 Projeção perspectiva — `Mat4.perspective`, `Camera.projection`

Com `f = 1 / tan(fovY / 2)`:

```
P = | f/aspect  0        0                        0                  |
    | 0         f        0                        0                  |
    | 0         0   (far+near)/(near−far)   2·far·near/(near−far)    |
    | 0         0       −1                        0                  |
```

Valores usados: `fovY = 45°`, `near = 0,1`, `far = 1000`, e `aspect = largura/altura` atualizado em `Renderer.reshape` (`Renderer.computeAspectRatio`), o que impede que as esferas fiquem achatadas ao redimensionar a janela.

**Verificação:** a matriz coincide com a referência do `gluPerspective` com tolerância 10⁻⁵, e os planos `near` e `far` são mapeados em `z = −1` e `z = +1` no NDC (`Mat4Test`).

### 4.7 Câmera orbital — `Camera.eye`, `Mat4.lookAt`, `Camera.view`

A câmera orbita um ponto `alvo` em coordenadas esféricas (ângulos `yaw` e `pitch`, distância `d`):

```
olho = alvo + d · ( cos(pitch)·sin(yaw),  sin(pitch),  cos(pitch)·cos(yaw) )
```

A matriz de visão é construída por `lookAt`:

```
f = normalizar(alvo − olho);   s = normalizar(f × cima);   u = s × f

V = |  s.x   s.y   s.z   −s·olho |
    |  u.x   u.y   u.z   −u·olho |
    | −f.x  −f.y  −f.z    f·olho |
    |  0     0     0      1      |
```

Restrições: `pitch ∈ [−89°, 89°]`, para que `f` nunca fique paralelo a `cima` (o produto vetorial se anularia), e `d ∈ [3, 400]`.

**Verificação:** com o olho em `(0, 0, 5)` olhando a origem, `V = T(0, 0, −5)` (`Mat4Test`). A pose inicial (`pitch = 25°`, `d = 140`) foi escolhida por teste: 360 pontos da órbita mais externa (Netuno) precisam cair dentro do volume de recorte em 16:9 e em 4:3. Com `d = 110`, a sugestão inicial do escopo, Netuno saía pelas bordas (`CameraTest.initialPoseShowsTheWholeSolarSystem`).

### 4.8 Navegação — `Camera.orbit`, `Camera.zoom`, `Camera.pan`, `InputController`

```
Rotação (arrastar com o botão esquerdo):  yaw   ← yaw   − 0,3°·Δx
                                          pitch ← pitch + 0,3°·Δy
Zoom (roda do mouse):                      d ← d · 1,1^passos
Pan (arrastar com o botão direito):        alvo ← alvo + s·(−Δx·k·d) + u·(Δy·k·d),   k = 0,0015
```

Os vetores `s` e `u` são a primeira e a segunda linha da matriz de visão (`Camera.screenRight`, `Camera.screenUp`), de modo que o *pan* acontece **no plano da tela** e é **proporcional à distância**: arrastar a mesma quantidade de pixels move a cena igualmente, perto ou longe.

### 4.9 Foco suave em um corpo — `CameraFocus.update`

Ao pressionar `n ∈ {0, …, 8}`, o alvo e a distância são interpolados linearmente em 0,5 s, a partir dos valores atuais (`Vec3.lerp`):

```
λ(t)     = min(t / 0,5 s, 1)
alvo(t)  = alvo₀ + (posição(corpo) − alvo₀) · λ(t)
d(t)     = d₀ + (8·r − d₀) · λ(t)
```

Depois da transição, o alvo segue a posição do corpo a cada quadro e a distância fica livre para o usuário ajustar.

### 4.10 Malha esférica (UV-sphere) — `SphereMesh.generate`

Para `i ∈ [0, stacks]` (latitude) e `j ∈ [0, slices]` (longitude):

```
φ = π · i / stacks            θ = 2π · j / slices
posição = ( sin φ · cos θ,  cos φ,  −sin φ · sin θ )      (raio 1; a escala vem de S(r))
normal  = posição
uv      = ( j / slices,  i / stacks )

vértices = (stacks + 1)(slices + 1)        índices = 6 · stacks · slices
```

Cada quadrilátero vira os triângulos `(a, b, c)` e `(c, b, d)`. O sinal negativo em `z` faz a longitude crescer no mesmo sentido de `R_y(+θ)`. Com isso, os triângulos ficam **anti-horários vistos de fora**, compatíveis com `GL_CULL_FACE`, e a textura não aparece espelhada. A coluna `j = slices` duplica a `j = 0` com `u = 1`, fechando a costura sem descontinuidade. Com 48 × 64 a malha tem 3185 vértices e 6144 triângulos, gerados uma única vez e reutilizados por todos os corpos via VBO.

**Verificação (`SphereMeshTest`):** contagens de vértices e índices; normais unitárias (±10⁻⁶); UVs em `[0, 1]`; todos os triângulos não degenerados anti-horários vistos de fora; área total ≈ 4π.

### 4.11 Iluminação — `Lighting.configure`, `Lighting.placeSunLight`

O Sol é uma **luz pontual** (`GL_LIGHT0`) na posição homogênea `(0, 0, 0, 1)` (`w = 1` indica ponto, não direção), reenviada a cada quadro logo após a matriz de visão. Com ambiente global `0,05`, difusa branca e o material vindo da cor do corpo (`GL_COLOR_MATERIAL`):

```
cor_vértice = 0,05 · m + max(N·L, 0) · m          onde L = normalizar(posição_Sol − vértice)
cor_final   = cor_vértice · textura(u, v)         (GL_MODULATE)
```

`GL_NORMALIZE` renormaliza as normais depois do `glScalef(r)`, sem o que planetas grandes ficariam superexpostos. O Sol é desenhado sem iluminação (`Renderer.isLitByTheSun`).

### 4.12 Orientação das texturas — `TextureManager.bindNorthUp`

O JOGL entrega a imagem com `t = 0` na base, mas a malha usa `v = 0` no polo norte. Em vez de alterar a malha, a matriz de textura converte a coordenada a partir da orientação informada por cada imagem (`Texture.getImageTexCoords`):

```
t = topo + v · (base − topo)          →  matriz de textura = T(0, topo, 0) · S(1, base − topo, 1)
```

### 4.13 Órbitas, anéis e fundo — `OrbitRing`, `RingMesh`, `CelestialTransforms.ringFrame`, `StarrySky.transform`

```
Órbita:  círculo unitário (cos θ_k, 0, −sin θ_k), k = 0…127, escalado por S(d, 1, d) no referencial do pai
Anel:    faixa entre 1,2·r e 2,3·r (GL_TRIANGLE_STRIP), u = 0 na borda interna e 1 na externa,
         desenhado em  R_z(ε) · S(r)  → herda a inclinação de Saturno (26,73°), não sua rotação
Fundo:   esfera de raio 900 em  T(olho) · S(−900, 900, 900)
```

Como o fundo é centrado no **olho**, *pan* e *zoom* (que movem o olho) não o deslocam; só a rotação da câmera o move. A escala `−900` em `x` desfaz o espelhamento de quem vê a textura por dentro da esfera.

---

## 5. Implementação

### 5.1 Organização do trabalho

O backlog do escopo foi dividido em épicos: fundação, matemática, simulação, câmera, visual e qualidade. Cada ticket foi implementado numa *branch* própria e entregue como um *pull request* com descrição, critérios de aceite verificados e testes. Os commits seguem o padrão *Conventional Commits* com o identificador do ticket (por exemplo, `feat(render): ... [SS-08]`).

### 5.2 Decisões de projeto

| Decisão | Motivo |
|---|---|
| Pipeline fixo GL2 com VBO | A pilha de matrizes ilustra a hierarquia de forma direta; VBOs mantêm o desempenho. |
| `Mat4` própria em vez de usar só as funções do GL | Permite **testar** toda a matemática sem GPU e calcular posições na CPU (foco da câmera). |
| Malha única para todos os corpos | Uma UV-sphere de raio 1 é escalada por `S(r)`: um único upload, menos memória. |
| Escala artística de raios e distâncias | Com a escala real, os planetas teriam menos de um pixel. Períodos e inclinações continuam reais. |
| Órbitas e anéis numa segunda passada | Objetos translúcidos são desenhados depois dos opacos e sem escrever no *depth buffer*. |
| Entrada aplicada no quadro | Eventos do AWT só acumulam estado; o OpenGL e a câmera são mexidos numa única *thread*. |
| `FrameController` / `FrameUpdater` | O `Renderer` só desenha; a ordem entrada → relógio → foco fica explícita e testável. |
| Builder em `CelestialBody` | Evita construtores com nove parâmetros e valida os dados de cada corpo. |
| Sem vsync, com `FPSAnimator(60)` | Medido: com vsync a aplicação caía para 46–50 FPS nesta máquina; sem vsync, 62 FPS estáveis (ver 6.2). |

### 5.3 Funcionalidades entregues

- Sol, 8 planetas e Lua com períodos e inclinações reais, órbitas e rotações animadas.
- Hierarquia Sol → planeta → Lua com a pilha de matrizes do GL2.
- Iluminação pontual a partir do Sol (lado diurno e noturno), que pode ser desligada (`L`).
- Texturas 2K (Solar System Scope, CC BY 4.0) com mipmaps e cor *fallback* caso uma textura falte.
- Anéis de Saturno com transparência, visíveis dos dois lados.
- Fundo estrelado da Via Láctea.
- Linhas das órbitas (`O`), inclusive a da Lua em volta da Terra.
- Câmera orbital com rotação, *pan* e *zoom*; foco em qualquer corpo com as teclas `0`–`8`.
- Controle do tempo: pausa (`Espaço`), velocidade (`+`/`−`) e *reset* (`R`).
- HUD com FPS, tempo simulado, velocidade, corpo em foco e legenda de controles (`H`).
- Modos `--wireframe` (inspeção da malha) e `--debug-gl` (todo erro OpenGL vira exceção).

### 5.4 Problemas encontrados e soluções

| Problema | Diagnóstico | Solução |
|---|---|---|
| Texturas de cabeça para baixo (Antártida no topo da Terra) | O JOGL carrega a imagem com `t = 0` na base; a malha usa `v = 0` no norte. | Matriz de textura em `TextureManager.bindNorthUp` (seção 4.12). |
| *Zoom* com muitos passos lançava exceção | `d · 1,1^passos` estourava para `Infinity` antes do limite ser aplicado. | O limite passou a ser aplicado em `double`, antes da conversão para `float` (`Camera.zoom`). |
| Órbitas sumiam na frente do Sol | Desenhadas antes dos corpos e sem escrever profundidade, eram cobertas pelo Sol. | Passada translúcida depois dos opacos. |
| 46–50 FPS com vsync | Um quadro custa ~0,75 ms; a perda vinha da interação do vsync com o `GLCanvas` no Windows. | `setSwapInterval(0)` + `FPSAnimator(60)` → 62 FPS. |
| Memória crescendo ~1,85 MB/min | Histogramas do heap (`jcmd`) mostraram um `GlyphVector` por quadro: o `TextRenderer` guarda em cache cada texto distinto, e a linha de tempo do HUD muda a cada quadro. | O HUD passou a desenhar caractere a caractere (cache limitado aos caracteres usados). |

### 5.5 Testes automatizados

Há 21 classes de teste e 235 casos (JUnit 5). Elas cobrem a matemática, o modelo, a câmera, a entrada, o foco e as partes testáveis da renderização (geometria das malhas, transformações por corpo, textos do HUD, existência das texturas). O build (`mvnw verify`) falha se a cobertura de linhas de `math` ou `modelo` ficar abaixo de 80%.

---

## 6. Resultados

As capturas abaixo foram feitas na aplicação rodando no Windows 11, com GPU AMD Radeon integrada, OpenGL 4.6 (perfil de compatibilidade) e JDK 17.0.12.

![Visão geral: Sol, planetas, órbitas, fundo estrelado e HUD](imagens/visao-geral.jpg)

*Figura 1 — Visão inicial (pitch 25°, distância 140): o sistema inteiro cabe na tela, com órbitas, anéis de Saturno, fundo estrelado e HUD.*

![Foco na Terra com a Lua](imagens/foco-terra.jpg)

*Figura 2 — Foco na Terra (tecla `3`): lado diurno voltado ao Sol, eixo inclinado (23,44°), Lua texturizada e sua órbita em volta da Terra. A simulação está pausada e o HUD indica o estado.*

![Júpiter iluminado pelo Sol](imagens/iluminacao-jupiter.jpg)

*Figura 3 — Foco em Júpiter (tecla `5`): o lado voltado para o Sol (à esquerda) é iluminado e o oposto fica escuro, com ambiente de 0,05.*

![Saturno e seus anéis](imagens/saturno.jpg)

*Figura 4 — Saturno (tecla `6`): os anéis acompanham a inclinação de 26,73°, passam atrás do planeta em cima e na frente embaixo, e a divisão de Cassini é transparente.*

![Modo wireframe](imagens/wireframe-terra.jpg)

*Figura 5 — Modo `--wireframe`: a UV-sphere (48 × 64) sobre a textura da Terra; só a metade da frente é desenhada, confirmando a ordem anti-horária dos triângulos.*

### 6.1 Testes

| Medida | Resultado |
|---|---|
| Casos de teste | **235**, 0 falhas (`./mvnw clean verify`) |
| Cobertura de linhas — `math` | **91,7%** (122/133) |
| Cobertura de linhas — `modelo` | **99,5%** (203/204) |
| Cobertura de linhas — `camera` | 100% (47/47) |
| Avisos de compilação (`-Xlint:all`) | nenhum |

### 6.2 Desempenho

Medições com a janela em 1280 × 720 lógicos, GPU integrada e monitor de 60 Hz:

| Configuração | FPS |
|---|---|
| `FPSAnimator(60)` com vsync (configuração inicial) | 46–50 |
| Sem limite e sem vsync (custo real do quadro) | ~1300 (≈ 0,75 ms por quadro) |
| **`FPSAnimator(60)` sem vsync (configuração final)** | **62, estável** |

### 6.3 Robustez

| Verificação | Resultado |
|---|---|
| Execução com `DebugGL2` (`--debug-gl`) percorrendo todas as teclas e gestos de mouse | 0 erros OpenGL |
| 10 minutos rodando a 160 dias/s, com o heap medido após GC a cada minuto | Heap estável em ~9,6 MB; memória do processo estável em ~475 MB |
| Textura ausente (`urano.jpg` removido) | Aviso no console; o corpo usa a cor *fallback* e a aplicação continua |
| Fechar a janela | O animator para, os VBOs e as texturas são liberados no `dispose()` e o processo encerra |

---

## 7. Conclusão

O projeto atingiu os objetivos propostos: a aplicação renderiza o Sistema Solar em 3D, a 60 FPS, com hierarquia de transformações, projeção perspectiva, iluminação, texturas e navegação livre. Os modelos matemáticos da disciplina estão implementados de forma explícita (matrizes 4×4 próprias, composição hierárquica, `lookAt`, perspectiva e malha esférica) e verificados por testes automatizados, independentes da placa de vídeo.

A separação entre matemática, modelo, câmera e renderização se mostrou o principal acerto. Ela permitiu validar cada fórmula isoladamente e reaproveitar a mesma composição de matrizes tanto no desenho (pilha do GL2) quanto na CPU (foco da câmera). A verificação contínua, com testes, execução da aplicação e medição de desempenho e memória, encontrou defeitos que não apareceriam só olhando o código: as texturas invertidas, o *zoom* que estourava e o vazamento de memória no HUD.

### 7.1 Limitações

- **Escala artística:** raios e distâncias não são proporcionais aos reais.
- **Órbitas circulares e coplanares:** sem excentricidade nem inclinação orbital; as órbitas são paramétricas, sem física gravitacional.
- **Pipeline fixo (GL2):** é obsoleto no OpenGL moderno; sombras, eclipses e iluminação por pixel exigiriam *shaders*.
- **Anéis sem iluminação:** com a normal do disco quase perpendicular à luz, ficariam escuros em quase todos os ângulos.
- **Sem vsync:** pode haver *tearing* ocasional em movimentos rápidos.
- **Satélites:** só a Lua está modelada.
- **Plataforma:** os testes de desempenho foram feitos em uma única máquina (Windows 11, GPU AMD integrada).

### 7.2 Trabalhos futuros

Órbitas elípticas pela equação de Kepler, brilho (*halo*) do Sol, cinturão de asteroides com *instancing* (itens *stretch* do escopo), migração para o perfil *core* com *shaders* (iluminação por pixel e sombras) e mais satélites (luas de Júpiter e Saturno).

---

## 8. Referências

1. SHREINER, D.; SELLERS, G.; KESSENICH, J.; LICEA-KANE, B. *OpenGL Programming Guide: The Official Guide to Learning OpenGL* (Red Book). 8. ed. Addison-Wesley, 2013.
2. HUGHES, J. F.; VAN DAM, A.; McGUIRE, M.; SKLAR, D. F.; FOLEY, J. D.; FEINER, S. K.; AKELEY, K. *Computer Graphics: Principles and Practice*. 3. ed. Addison-Wesley, 2013.
3. MARSCHNER, S.; SHIRLEY, P. *Fundamentals of Computer Graphics*. 4. ed. CRC Press, 2016.
4. SEGAL, M.; AKELEY, K. *The OpenGL Graphics System: A Specification (Version 2.1)*. Khronos Group, 2006.
5. AHN, Song Ho. *OpenGL Projection Matrix*; *OpenGL Sphere*; *OpenGL Transformation*. Disponível em: <https://www.songho.ca/opengl/>.
6. JOGAMP. *JOGL — Java Binding for the OpenGL API*. Disponível em: <https://jogamp.org/jogl/www/>.
7. NASA. *Planetary Fact Sheet*. Disponível em: <https://nssdc.gsfc.nasa.gov/planetary/factsheet/>.
8. SOLAR SYSTEM SCOPE. *Solar Textures* (licença CC BY 4.0). Disponível em: <https://www.solarsystemscope.com/textures/>.
9. MARTIN, R. C. *Clean Code: A Handbook of Agile Software Craftsmanship*. Prentice Hall, 2008.
10. Escopo técnico do projeto: `docs/escopo-sistema-solar.md` (repositório do trabalho).
