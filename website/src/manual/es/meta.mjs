// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: 'Español',
  htmlLang: 'es',
  trail: 'Manual',
  chaptersLabel: 'Capítulos',
  languagesLabel: 'Idiomas',
  hubTitle: 'Manual de Micropolis',
  hubDescription:
    "Una guía breve para principiantes de Micropolis: primeros pasos, controles, las reglas del simulador de ciudades, sus peligros, consejos y créditos, comprobados con el código del juego.",
  chapters: {
    'getting-started': {
      title: 'Primeros pasos',
      summary: 'Instalar, fundar o cargar una ciudad, elegir la dificultad y construir tu primer pueblo.',
      description: 'Instala Micropolis, funda o carga una ciudad, elige una dificultad y construye tu primer pueblo en diez minutos.',
    },
    controls: {
      title: 'Controles e interfaz',
      summary: 'Ratón, teclado, las ventanas del juego y cómo leerlas.',
      description:
        'Controles de ratón y teclado de Micropolis, y un recorrido por la ventana principal, el indicador de demanda, el minimapa, el presupuesto, la evaluación y los gráficos.',
    },
    mechanics: {
      title: 'Objetivo y mecánicas básicas',
      summary: 'Zonas, electricidad, carreteras, servicios, dinero, evaluación y todas las herramientas con su coste.',
      description:
        "Cómo funciona una ciudad de Micropolis: el objetivo, las zonas y la demanda, la electricidad, las carreteras, los servicios, los impuestos y el presupuesto, la evaluación, las categorías de ciudad y todas las herramientas con su coste. Comprobado con el código del juego.",
    },
    world: {
      title: 'El mundo y sus peligros',
      summary: 'Terreno, valor del suelo, contaminación, delincuencia, tráfico, incendios, catástrofes y los escenarios.',
      description:
        "Terreno, valor del suelo, contaminación, delincuencia, tráfico, incendios y catástrofes de Micropolis, y qué ocurre en cada escenario. Comprobado con el código del juego.",
    },
    'modern-mode': {
      title: 'El modo moderno y sus efectos',
      summary: 'Luz, sombras, agua, fuego y los demás efectos del mapa del modo moderno, y cómo activarlos.',
      description:
        'Los efectos del mapa del modo moderno de Micropolis: luz según el reloj, sombras, agua, efectos de fuego y catástrofes, la calidad de los efectos, qué necesita una tarjeta gráfica, el modo foto y la pantalla de título viva.',
    },
    'how-it-thinks': {
      title: 'Cómo piensa el modelo',
      summary: 'Qué supone la simulación, dónde exagera y qué interruptor lo cambia.',
      description: 'Las suposiciones de la simulación urbana de Micropolis: empleo, impuestos, tráfico, valor del suelo, contaminación y más, qué se exagera y qué regla lo cambia.',
    },
    tips: {
      title: 'Consejos, preguntas frecuentes y créditos',
      summary: 'Consejos para principiantes, solución de problemas, respuestas, ayuda y créditos.',
      description:
        'Consejos para principiantes de Micropolis, respuestas a las preguntas más habituales, qué hacer cuando una ciudad va mal, dónde pedir ayuda y quién ha hecho el juego.',
    },
  },
};
