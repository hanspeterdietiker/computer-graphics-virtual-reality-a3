<div align="center">

# 🌌 Sistema Solar 3D em OpenGL

**Trabalho A3 — Computação Gráfica e Realidade Virtual**

[![Java CI with Maven](https://github.com/hanspeterdietiker/computer-graphics-virtual-reality-A3/actions/workflows/ci.yml/badge.svg)](https://github.com/hanspeterdietiker/computer-graphics-virtual-reality-A3/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![JOGL](https://img.shields.io/badge/JOGL-2.5.0-5586A4)
![OpenGL](https://img.shields.io/badge/OpenGL-GL2-5586A4?logo=opengl&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

| | |
|---|---|
| 🏫 **Instituição** | UNIFACS |
| 👨‍🏫 **Professor** | Enderson Nobre Santos |
| 👥 **Integrantes** | Hanspeter Dietiker<br>Edioelson Júnior A. B. Teixeira |
| 📅 **Entrega** | 03/12/2026 |

---

## 📑 Sumário

- [Descrição do Projeto](#-descrição-do-projeto)
- [Capturas de Tela](#️-capturas-de-tela)
- [Integrantes do Grupo](#-integrantes-do-grupo)
- [Tecnologias](#️-tecnologias)
- [Arquitetura do Código](#️-arquitetura-do-código)
- [Modelos Matemáticos](#-modelos-matemáticos)
- [Como Executar](#-como-executar)
- [Controles](#-controles)
- [Documentação](#-documentação)
- [Avaliação](#-avaliação)
- [Créditos](#-créditos)
- [Licença](#-licença)

---

## 📝 Descrição do Projeto

Aplicação gráfica desktop desenvolvida em **Java** com a API **OpenGL** (via JOGL) que renderiza um ambiente tridimensional simulando o **Sistema Solar**, demonstrando na prática os conceitos de modelagem computacional e computação gráfica.

A simulação apresenta o Sol, os 8 planetas e a Lua em um ambiente 3D, aplicando **matrizes de transformação geométrica** para representar as órbitas (translação) e as rotações dos corpos em torno de seus próprios eixos e do Sol.

**Principais características:**

- 🪐 Hierarquia de transformações `Sol → Planeta → Lua`, com períodos e inclinações reais
- ⏱️ Animação a 60 FPS com *delta time*, independente da taxa de quadros
- 🎥 Câmera orbital com rotação, pan, zoom e foco que acompanha o corpo escolhido
- 💡 Iluminação a partir do Sol, texturas 2K, anéis de Saturno e fundo estrelado
- 📟 HUD com FPS, tempo simulado, velocidade, corpo em foco e legenda dos controles
- 🧪 Matemática e modelo cobertos por testes unitários (cobertura ≥ 80% verificada no build)

---

## 🖼️ Capturas de Tela

![Visão geral do Sistema Solar com órbitas, fundo estrelado e HUD](docs/imagens/visao-geral.jpg)

| Foco na Terra (`3`) | Foco em Saturno (`6`) |
|---|---|
| ![Terra iluminada pelo Sol, com a Lua e sua órbita](docs/imagens/foco-terra.jpg) | ![Saturno com os anéis inclinados](docs/imagens/saturno.jpg) |

---

## 👥 Integrantes do Grupo

| Nome | RA |
|---|---|
| Hanspeter Dietiker | 1272313332 |
| Edioelson Júnior A. B. Teixeira | 1272318423 |

---

## 🛠️ Tecnologias

| Item | Escolha | Motivo |
|---|---|---|
| Linguagem | **Java 17 (LTS)** | Exigência do trabalho; versão estável com o JOGL |
| Binding OpenGL | **JOGL 2.5.0** | Integração com Swing via `GLCanvas` |
| Perfil OpenGL | **GL2** (pipeline fixo + VBO) | Permite mostrar a hierarquia de transformações de forma didática com `glPushMatrix`/`glPopMatrix` |
| Build | **Maven** (com Maven Wrapper) | Resolve dependências e nativos do JOGL; abre em IntelliJ e Eclipse |
| Testes | **JUnit 5** + **JaCoCo** | Testa a matemática e o modelo sem contexto gráfico; o build exige ≥ 80% de cobertura em `math` e `modelo` |
| CI | **GitHub Actions** | Roda `mvnw verify` (testes + cobertura) a cada *push* e *pull request* na `main` |

---

## 🏗️ Arquitetura do Código

O projeto é modular, separando janela, renderização, simulação, câmera e matemática:

```
src/main/java/br/unifacs/a3/sistemasolar/
├── Main.java        # ponto de entrada: valida o ambiente, lê as flags e abre a janela
├── app/             # Window, InputController, CameraFocus, FrameUpdater
├── render/          # Renderer, SphereMesh, CelestialTransforms, Lighting, TextureManager,
│                    # OrbitRing, RingMesh, StarrySky, Hud, Scene, ViewOptions, RenderSettings
├── modelo/          # CelestialBody, PlanetaryRings, SolarSystemCatalog, SimulationClock
├── camera/          # Camera (projeção perspectiva + lookAt orbital)
├── math/            # Vec3 e Mat4 (column-major)
└── exception/       # AwtInternalsNotOpenException
src/main/resources/texturas/   # 10 mapas 2K dos corpos, anel de Saturno e Via Láctea
```

| Componente | Responsabilidade |
|---|---|
| **Main / Window** | Ponto de entrada. Cria o `JFrame` 1280×720 com `GLCanvas`, o `FPSAnimator` (60 FPS) e liga cena, entrada e renderização. |
| **InputController** | Registra mouse e teclado na thread do AWT; as ações pendentes são aplicadas só no início de cada quadro (sem condição de corrida com o animator). |
| **FrameUpdater** | Ordem de cada quadro: aplica a entrada → avança o relógio → atualiza o foco da câmera. |
| **CameraFocus** | Teclas `0`–`8`: leva a câmera até o corpo em 0,5 s e passa a segui-lo, calculando a posição mundial com `Mat4`. |
| **Renderer** | `GLEventListener`: fundo estrelado → corpos (hierarquia com `glPushMatrix`/`glPopMatrix`) → órbitas e anéis translúcidos → HUD. |
| **CelestialTransforms** | Monta as matrizes de órbita `R_y(θ)·T(d)` e locais `R_z(inclinação)·R_y(rotação)·S(r)` de cada corpo. |
| **SphereMesh** | Gera a UV-sphere (posições, normais, UVs e índices) uma única vez, em VBO, e a reutiliza para todos os corpos. |
| **Lighting / TextureManager** | `GL_LIGHT0` pontual no Sol; texturas carregadas com mipmaps e cor *fallback* se faltarem. |
| **CelestialBody / SolarSystemCatalog** | Dados de cada corpo (raio, distância, períodos, inclinação, textura, anéis, satélites) e a árvore Sol → planetas → Lua. |
| **SimulationClock** | Tempo simulado em dias, pausa e velocidade (0,125 a 512 dias/s). |
| **Camera** | Matrizes de projeção e de visão a partir de alvo, yaw, pitch e distância; rotação, pan e zoom com limites. |
| **Vec3 / Mat4** | Operações vetoriais e matriciais usadas em toda a cena. |

---

## 🧮 Modelos Matemáticos

O projeto faz uso intenso de modelos matemáticos da computação gráfica:

- **Matrizes de translação e rotação** — calculam a posição de cada planeta em sua órbita com base no tempo contínuo. A matriz de modelo de cada corpo é composta hierarquicamente:

  ```
  M_planeta = M_pai · R_y(θ_órbita) · T(d, 0, 0) · [ R_z(inclinação) · R_y(θ_rotação) · S(r) ]
  ```

- **Ângulos em função do tempo** — o tempo simulado é medido em dias:

  ```
  θ_órbita(dias)  = 360° · (dias / períodoOrbitalDias)          mod 360
  θ_rotação(dias) = 360° · (dias · 24 / períodoRotaçãoHoras)    mod 360
  ```

- **Projeção perspectiva** — garante a profundidade realista do cenário (`fovY = 45°`, `near = 0.1`, `far = 1000`).
- **Matriz de visualização (`lookAt`)** — câmera orbital em coordenadas esféricas ao redor de um ponto alvo.
- **Primitivas geométricas** — geração de malha esférica (UV-sphere) para a renderização volumétrica dos planetas:

  ```
  φ = π · i / stacks,   θ = 2π · j / slices
  posição = ( sin φ · cos θ,  cos φ,  −sin φ · sin θ ),   normal = posição
  ```

> O detalhamento completo das fórmulas está em [`docs/escopo-sistema-solar.md`](docs/escopo-sistema-solar.md#3-modelos-matemáticos-detalhamento).

---

## 🚀 Como Executar

### Pré-requisitos

- **JDK 17** (ou superior), com a variável `JAVA_HOME` apontando para ele.
- **Git**, para clonar o repositório.
- **Maven não é necessário:** o projeto inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`), que baixa o Maven 3.9.9 na primeira execução.
- O **JOGL 2.5.0** e os nativos de Windows, Linux e macOS são baixados automaticamente pelo Maven (repositório da JogAmp).
- Driver de vídeo com suporte ao perfil **OpenGL GL2**.

### Obter o código

```bash
git clone https://github.com/hanspeterdietiker/computer-graphics-virtual-reality-A3.git
cd computer-graphics-virtual-reality-A3
```

### Compilar, testar e executar

**Windows (PowerShell / cmd)**

```powershell
.\mvnw.cmd clean package       # compila, roda os testes e gera o JAR em target/
.\mvnw.cmd test                # roda apenas os testes (JUnit 5)
.\mvnw.cmd verify              # testes + verificação de cobertura (relatório em target/site/jacoco)
.\mvnw.cmd compile exec:java   # executa a aplicação
```

**Linux / macOS / Git Bash**

```bash
./mvnw clean package
./mvnw test
./mvnw verify
./mvnw compile exec:java
```

### Opções de execução

| Argumento | Efeito |
|---|---|
| `--wireframe` | Desenha as malhas em modo linha (`glPolygonMode(GL_LINE)`), sem o fundo estrelado |
| `--debug-gl` | Envolve o contexto com `DebugGL2`: qualquer erro OpenGL vira exceção no console |

```bash
./mvnw compile exec:java -Dexec.args="--wireframe"
./mvnw compile exec:java -Dexec.args="--debug-gl"
```

### Abrir na IDE

- **IntelliJ IDEA:** *File → Open* e selecione a pasta do projeto (ou o `pom.xml`). O projeto Maven é importado automaticamente.
- **Eclipse:** *File → Import → Maven → Existing Maven Projects* e selecione a pasta do projeto.

Execute a classe `br.unifacs.a3.sistemasolar.Main` adicionando nas **VM options** da configuração de execução:

```
--add-opens java.desktop/sun.awt=ALL-UNNAMED
```

> [!NOTE]
> O JOGL acessa classes internas do AWT por reflexão, e o Java 17 bloqueia esse acesso por padrão. Pelo `mvnw exec:java` a flag já é aplicada automaticamente (arquivo `.mvn/jvm.config`). Sem ela, a aplicação encerra com `AwtInternalsNotOpenException` explicando o que fazer.

---

## 🎮 Controles

| Entrada | Ação |
|---|---|
| Arrastar com botão esquerdo | Rotacionar a câmera (yaw/pitch, pitch limitado a ±89°) |
| Arrastar com botão direito | Pan no plano da tela, proporcional à distância (libera o foco) |
| Roda do mouse | Zoom (distância de 3 a 400) |
| `0` – `8` | Focar no Sol (`0`) ou no planeta *n* (`1` Mercúrio … `8` Netuno), no teclado principal ou numérico |
| `Espaço` | Pausar / retomar a simulação (a câmera continua respondendo) |
| `+` / `-` | Dobrar / reduzir à metade a velocidade (padrão 10 dias/s) |
| `O` | Mostrar / esconder órbitas |
| `L` | Ligar / desligar iluminação |
| `R` | Resetar câmera, foco e tempo |
| `H` | Mostrar / esconder a legenda de controles no HUD |
| `Esc` | Sair |

---

## 📚 Documentação

- [**Relatório técnico**](docs/relatorio-tecnico.md) ([PDF](docs/relatorio-tecnico.pdf)) — introdução, fundamentação, arquitetura, modelos matemáticos com a classe/método de cada fórmula, implementação, resultados e conclusão.
- [**Escopo técnico**](docs/escopo-sistema-solar.md) — decisões técnicas, diagrama de classes, detalhamento matemático, dados dos corpos celestes, backlog de tickets (`SS-XX`) e planejamento de sprints.
- Commits seguem o padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/), referenciando o ticket (ex.: `feat(render): ... [SS-04]`).

---

## 📊 Avaliação

Projeto referente à avaliação A3, contemplando:

| Entregável | Pontos | Status |
|---|:---:|:---:|
| Código-fonte em Java | 10 | ✅ |
| Relatório Técnico | 10 | ✅ |
| Apresentação | 10 | ⏳ |

---

## 🙏 Créditos

- **Texturas dos corpos celestes:** [Solar System Scope](https://www.solarsystemscope.com/textures/), distribuídas sob a licença [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Os mapas 2K originais (`2k_sun`, `2k_mercury`, `2k_venus_atmosphere`, `2k_earth_daymap`, `2k_moon`, `2k_mars`, `2k_jupiter`, `2k_saturn`, `2k_uranus`, `2k_neptune`) foram apenas renomeados para `src/main/resources/texturas/`.
- **Dados dos corpos celestes:** [NASA Planetary Fact Sheet](https://nssdc.gsfc.nasa.gov/planetary/factsheet/).

---

## 📄 Licença

Distribuído sob a licença **MIT**. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.
