// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: 'Deutsch',
  htmlLang: 'de',
  trail: 'Anleitung',
  chaptersLabel: 'Kapitel',
  languagesLabel: 'Sprachen',
  hubTitle: 'Micropolis-Anleitung',
  hubDescription:
    'Eine kurze Einführung in Micropolis für Einsteiger: erste Schritte, Steuerung und die Regeln der Stadtsimulation, ihre Gefahren, Tipps und Mitwirkende, geprüft am Code des Spiels.',
  chapters: {
    'getting-started': {
      title: 'Erste Schritte',
      summary: 'Installieren, eine Stadt gründen oder laden, den Schwierigkeitsgrad wählen und die erste Kleinstadt bauen.',
      description: 'Micropolis installieren, eine Stadt gründen oder laden, einen Schwierigkeitsgrad wählen und in zehn Minuten die erste Kleinstadt bauen.',
    },
    controls: {
      title: 'Steuerung und Oberfläche',
      summary: 'Maus, Tastatur, die Fenster des Spiels und wie man sie liest.',
      description:
        'Maus- und Tastatursteuerung von Micropolis sowie ein Rundgang durch das Hauptfenster, die Nachfrageanzeige, die Minikarte, den Haushalt, die Bewertung und die Diagramme.',
    },
    mechanics: {
      title: 'Ziel und Spielmechanik',
      summary: 'Gebiete, Strom, Straßen, Dienste, Geld, Bewertung und jedes Werkzeug mit seinen Kosten.',
      description:
        'Wie eine Micropolis-Stadt funktioniert: das Ziel, Gebiete und Nachfrage, Strom, Straßen, Dienste, Steuern und Haushalt, die Bewertung, die Stadtklassen und jedes Werkzeug mit seinen Kosten. Geprüft am Code des Spiels.',
    },
    world: {
      title: 'Die Welt und ihre Gefahren',
      summary: 'Gelände, Grundstückswert, Luftverschmutzung, Kriminalität, Verkehr, Feuer, Katastrophen und die Szenarien.',
      description:
        'Gelände, Grundstückswert, Luftverschmutzung, Kriminalität, Verkehr, Feuer und die Katastrophen von Micropolis sowie was in jedem Szenario geschieht. Geprüft am Code des Spiels.',
    },
    'modern-mode': {
      title: 'Der moderne Modus und seine Effekte',
      summary: 'Licht, Schatten, Wasser, Feuer und die weiteren Karteneffekte des modernen Modus und wie man sie schaltet.',
      description:
        'Die Karteneffekte des modernen Modus von Micropolis: Licht nach der Uhr, Schatten, Wasser, Feuer- und Katastropheneffekte, die Effektqualität, was eine Grafikkarte braucht, der Fotomodus und der lebendige Titelbildschirm.',
    },
    'how-it-thinks': {
      title: 'So denkt das Modell',
      summary: 'Was die Simulation annimmt, wo sie übertreibt und welcher Schalter das ändert.',
      description: 'Die Annahmen hinter der Stadtsimulation Micropolis: Arbeit, Steuern, Verkehr, Bodenwert, Verschmutzung und mehr, was übertrieben ist und welche Regel es ändert.',
    },
    tips: {
      title: 'Tipps, FAQ und Mitwirkende',
      summary: 'Tipps für Einsteiger, Fehlersuche, Antworten, Hilfe und die Mitwirkenden.',
      description:
        'Tipps für Micropolis-Einsteiger, Antworten auf häufige Fragen, was zu tun ist, wenn eine Stadt aus dem Ruder läuft, wo es Hilfe gibt und wer das Spiel gemacht hat.',
    },
  },
};
