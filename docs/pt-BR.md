# DWR Runner para Android

[Baixar APK beta ARM64](https://github.com/Lucasavelar90/winlator-dwr-android/releases/tag/v11.3-dwr.1) · [Compilar o projeto](build.md) · [English](../README.md)

O DWR Runner configura o Winlator para abrir a versão Windows de **Digimon World: Reloaded**. O controle físico e o virtual comandam o jogador 1. A distribuição é independente, sem vínculo oficial com Digibaguette, Bandai Namco ou a equipe do Winlator.

## Instalação

1. Obtenha o instalador de Windows no [Discord do Reloaded](https://discord.com/invite/Cqv5Z89wbR) e instale o mod no PC. Você precisa de uma cópia própria do disco americano de Digimon World para PS1.
2. Copie a pasta instalada inteira para o armazenamento interno do Android. Preserve as subpastas e os arquivos auxiliares. Coloque também o BIN e o CUE gerados do seu disco na pasta do jogo.
3. Instale o APK da seção Releases, abra o DWR Runner e permita o acesso aos arquivos. Na primeira abertura, aguarde a preparação do Wine e do contêiner.
4. Caso o aplicativo peça o executável, selecione `Digimon World Reloaded.exe`. Quando o vídeo da introdução começar, aperte Start para pular.

```text
Download/
└── Digimon World Reloaded/
    ├── Digimon World Reloaded.exe
    ├── Digimon World Reloaded.pck
    ├── Digimon World (USA).bin
    ├── Digimon World (USA).cue
    └── … demais arquivos da instalação
```

O APK não contém o mod nem o jogo original. Use apenas arquivos confiáveis. A busca automática pode iniciar um executável com o nome esperado na pasta Download ou em outra pasta de jogo reconhecida. O Wine permite que o programa aberto acesse o armazenamento compartilhado mapeado no contêiner.

## Controles e progresso

- Analógico esquerdo ou direcional para mover. A confirma, B volta, Y abre o menu e Start pausa ou pula a introdução.
- Ao usar um controle reconhecido pelo Android, os botões na tela se escondem. Toque na tela ou desconecte o controle para que voltem.
- Os saves ficam em `%APPDATA%\Digimon World Reloaded\saves` dentro do contêiner. Este APK usa `io.dwrplayer` e mantém os dados separados do Winlator original e das versões de teste com `com.winlator`. Não há migração automática. Faça backup antes de desinstalar ou limpar os dados.
- Se o controle falhar, verifique se o Android o reconheceu, feche outras sessões do Winlator e reabra o aplicativo. Se o jogo não abrir, confira as pastas, a permissão de armazenamento e o suporte a Vulkan.

## O que foi testado

**GameSir X5s confirmado em partida no Galaxy S25 Ultra.** O jogador relatou que o controle físico funciona normalmente na versão de desenvolvimento, com o Reloaded 1.4.8 e o Winlator 11.3 na GPU Adreno 830. O toque e o controle USB simulado também funcionaram nos menus e na introdução.

A beta pública usa um pacote Android separado (`io.dwrplayer`). Essa compilação passou nos testes no computador e ainda precisa ser testada em um celular.

Para relatar um problema, informe aparelho, GPU, versão do Android, versão do jogo, modo do controle e passos para reproduzir. Remova dados pessoais dos registros. Não envie ROMs, arquivos do jogo ou saves.

[Licença LGPL 2.1](../LICENSE) · [Créditos do Winlator](upstream.md) · [Componentes](components.md)
