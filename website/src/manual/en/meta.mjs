// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: 'English',
  htmlLang: 'en',
  trail: 'Manual',
  chaptersLabel: 'Chapters',
  languagesLabel: 'Languages',
  hubTitle: 'Micropolis manual',
  hubDescription:
    "A short beginner guide to Micropolis: first steps, controls, and the rules of the city simulation, its dangers, tips and credits, checked against the game's code.",
  chapters: {
    'getting-started': {
      title: 'Getting started',
      summary: 'Install, found or load a city, set the difficulty and build your first town.',
      description: 'Install Micropolis, found or load a city, choose a difficulty and build your first town in ten minutes.',
    },
    controls: {
      title: 'Controls and interface',
      summary: 'Mouse, keyboard, the windows of the game and how to read them.',
      description:
        'Mouse and keyboard controls of Micropolis, and a tour of the main window, the demand indicator, the mini map, the budget, the evaluation and the graphs.',
    },
    mechanics: {
      title: 'Goal and core mechanics',
      summary: 'Zones, power, roads, services, money, evaluation, and every tool with its cost.',
      description:
        "How a Micropolis city works: the goal, zones and demand, power, roads, services, taxes and the budget, the evaluation, the city classes and every tool with its cost. Checked against the game's code.",
    },
    world: {
      title: 'The world and its dangers',
      summary: 'Terrain, land value, pollution, crime, traffic, fire, disasters and the scenarios.',
      description:
        "Terrain, land value, pollution, crime, traffic, fire and the disasters of Micropolis, and what happens in each scenario. Checked against the game's code.",
    },
    'modern-mode': {
      title: 'The modern mode and its effects',
      summary: 'Light, shadows, water, fire and the other map effects of the modern mode, and how to switch them.',
      description:
        'The map effects of the modern mode of Micropolis: light that follows the clock, shadows, water, fire and disaster effects, the effect quality, what needs a graphics card, photo mode and the living title screen.',
    },
    'how-it-thinks': {
      title: 'How the model thinks',
      summary: 'What the simulation assumes, where it exaggerates and which switch changes it.',
      description: 'The assumptions behind the Micropolis city simulation: jobs, taxes, traffic, land value, pollution and more, what is exaggerated and which rule changes it.',
    },
    tips: {
      title: 'Tips, FAQ and credits',
      summary: 'Beginner tips, troubleshooting, answers, support and the credits.',
      description:
        'Beginner tips for Micropolis, answers to common questions, what to do when a city goes wrong, where to get help, and who made the game.',
    },
  },
};
