// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: 'Français',
  htmlLang: 'fr',
  trail: 'Manuel',
  chaptersLabel: 'Chapitres',
  languagesLabel: 'Langues',
  hubTitle: 'Manuel de Micropolis',
  hubDescription:
    "Un court guide du débutant pour Micropolis : premiers pas, commandes et règles de la simulation de ville, ses dangers, des conseils et les crédits, vérifiés d'après le code du jeu.",
  chapters: {
    'getting-started': {
      title: 'Pour bien démarrer',
      summary: 'Installer le jeu, fonder ou charger une ville, choisir la difficulté et bâtir votre première commune.',
      description: 'Installez Micropolis, fondez ou chargez une ville, choisissez une difficulté et bâtissez votre première commune en dix minutes.',
    },
    controls: {
      title: 'Commandes et interface',
      summary: 'Souris, clavier, les fenêtres du jeu et comment les lire.',
      description:
        "Les commandes de Micropolis à la souris et au clavier, et un tour de la fenêtre principale, de l'indicateur de demande, de la minicarte, du budget, de l'évaluation et des graphiques.",
    },
    mechanics: {
      title: 'Objectif et mécanismes de base',
      summary: 'Zones, électricité, routes, services, argent, évaluation et chaque outil avec son coût.',
      description:
        "Comment fonctionne une ville de Micropolis : l'objectif, les zones et la demande, l'électricité, les routes, les services, les impôts et le budget, l'évaluation, les classes de ville et chaque outil avec son coût. Vérifié d'après le code du jeu.",
    },
    world: {
      title: 'Le monde et ses dangers',
      summary: 'Terrain, valeur du terrain, pollution, criminalité, circulation, incendies, désastres et scénarios.',
      description:
        "Terrain, valeur du terrain, pollution, criminalité, circulation, incendies et désastres de Micropolis, et ce qui se passe dans chaque scénario. Vérifié d'après le code du jeu.",
    },
    'modern-mode': {
      title: 'Le mode moderne et ses effets',
      summary: 'Lumière, ombres, eau, feu et les autres effets de carte du mode moderne, et comment les activer.',
      description:
        'Les effets de carte du mode moderne de Micropolis : lumière suivant l’horloge, ombres, eau, effets de feu et de catastrophes, qualité des effets, ce qui demande une carte graphique, mode photo et écran-titre vivant.',
    },
    'how-it-thinks': {
      title: 'Comment pense le modèle',
      summary: 'Ce que la simulation suppose, où elle exagère et quel réglage le change.',
      description: 'Les hypothèses de la simulation urbaine Micropolis : emplois, impôts, trafic, valeur du terrain, pollution et plus, ce qui est exagéré et quelle règle le change.',
    },
    tips: {
      title: 'Conseils, FAQ et crédits',
      summary: 'Conseils pour débutants, dépannage, réponses, assistance et crédits.',
      description:
        "Conseils pour débuter dans Micropolis, réponses aux questions fréquentes, que faire quand une ville tourne mal, où trouver de l'aide et qui a créé le jeu.",
    },
  },
};
