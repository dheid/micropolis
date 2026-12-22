// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: 'Português (Brasil)',
  htmlLang: 'pt-BR',
  trail: 'Manual',
  chaptersLabel: 'Capítulos',
  languagesLabel: 'Idiomas',
  hubTitle: 'Manual do Micropolis',
  hubDescription:
    'Um guia curto para iniciantes no Micropolis: primeiros passos, controles e as regras da simulação da cidade, seus perigos, dicas e créditos, conferidos com o código do jogo.',
  chapters: {
    'getting-started': {
      title: 'Primeiros passos',
      summary: 'Instalar, fundar ou carregar uma cidade, escolher a dificuldade e construir sua primeira cidadezinha.',
      description: 'Instale o Micropolis, funde ou carregue uma cidade, escolha uma dificuldade e construa sua primeira cidadezinha em dez minutos.',
    },
    controls: {
      title: 'Controles e interface',
      summary: 'Mouse, teclado, as janelas do jogo e como lê-las.',
      description:
        'Controles de mouse e teclado do Micropolis e um passeio pela janela principal, pelo indicador de demanda, pelo minimapa, pelo orçamento, pela avaliação e pelos gráficos.',
    },
    mechanics: {
      title: 'Objetivo e mecânicas básicas',
      summary: 'Zonas, energia, ruas, serviços, dinheiro, avaliação e todas as ferramentas com seu custo.',
      description:
        'Como funciona uma cidade do Micropolis: o objetivo, zonas e demanda, energia, ruas, serviços, impostos e orçamento, a avaliação, as categorias de cidade e todas as ferramentas com seu custo. Conferido com o código do jogo.',
    },
    world: {
      title: 'O mundo e seus perigos',
      summary: 'Terreno, valor do terreno, poluição, criminalidade, tráfego, incêndios, desastres e os cenários.',
      description:
        'Terreno, valor do terreno, poluição, criminalidade, tráfego, incêndios e os desastres do Micropolis, e o que acontece em cada cenário. Conferido com o código do jogo.',
    },
    'modern-mode': {
      title: 'O modo moderno e seus efeitos',
      summary: 'Luz, sombras, água, fogo e os outros efeitos do mapa do modo moderno, e como ligá-los.',
      description:
        'Os efeitos do mapa do modo moderno do Micropolis: luz que segue o relógio, sombras, água, efeitos de fogo e de desastres, a qualidade dos efeitos, o que exige placa de vídeo, o modo foto e a tela de título viva.',
    },
    'how-it-thinks': {
      title: 'Como o modelo pensa',
      summary: 'O que a simulação supõe, onde ela exagera e qual opção muda isso.',
      description: 'As suposições da simulação urbana Micropolis: empregos, impostos, trânsito, valor do terreno, poluição e mais, o que é exagerado e qual regra muda isso.',
    },
    tips: {
      title: 'Dicas, perguntas frequentes e créditos',
      summary: 'Dicas para iniciantes, solução de problemas, respostas, suporte e os créditos.',
      description:
        'Dicas para iniciantes no Micropolis, respostas às perguntas mais comuns, o que fazer quando uma cidade dá errado, onde obter ajuda e quem fez o jogo.',
    },
  },
};
