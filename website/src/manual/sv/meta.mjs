// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: 'Svenska',
  htmlLang: 'sv',
  trail: 'Handbok',
  chaptersLabel: 'Kapitel',
  languagesLabel: 'Språk',
  hubTitle: 'Handbok för Micropolis',
  hubDescription:
    'En kort nybörjarguide till Micropolis: första stegen, styrning och reglerna i stadssimuleringen, farorna, tips och medverkande, kontrollerade mot spelets kod.',
  chapters: {
    'getting-started': {
      title: 'Komma igång',
      summary: 'Installera, grunda eller ladda en stad, ställ in svårighetsgraden och bygg din första stad.',
      description: 'Installera Micropolis, grunda eller ladda en stad, välj svårighetsgrad och bygg din första stad på tio minuter.',
    },
    controls: {
      title: 'Styrning och gränssnitt',
      summary: 'Mus, tangentbord, spelets fönster och hur du läser dem.',
      description:
        'Mus- och tangentbordsstyrning i Micropolis samt en rundtur i huvudfönstret, efterfrågemätaren, minikartan, budgeten, utvärderingen och graferna.',
    },
    mechanics: {
      title: 'Mål och grundmekanik',
      summary: 'Zoner, ström, vägar, service, pengar, utvärdering och varje verktyg med sin kostnad.',
      description:
        'Så fungerar en stad i Micropolis: målet, zoner och efterfrågan, ström, vägar, service, skatter och budget, utvärderingen, stadsklasserna och varje verktyg med sin kostnad. Kontrollerat mot spelets kod.',
    },
    world: {
      title: 'Världen och dess faror',
      summary: 'Terräng, markvärde, förorening, brott, trafik, brand, katastrofer och scenarierna.',
      description:
        'Terräng, markvärde, förorening, brott, trafik, brand och katastrofer i Micropolis samt vad som händer i varje scenario. Kontrollerat mot spelets kod.',
    },
    'modern-mode': {
      title: 'Det moderna läget och dess effekter',
      summary: 'Ljus, skuggor, vatten, eld och de andra karteffekterna i det moderna läget, och hur man slår på dem.',
      description:
        'Karteffekterna i Micropolis moderna läge: ljus som följer klockan, skuggor, vatten, eld- och katastrofeffekter, effektkvaliteten, vad som kräver grafikkort, fotoläget och den levande titelskärmen.',
    },
    'how-it-thinks': {
      title: 'Så tänker modellen',
      summary: 'Vad simulationen antar, var den överdriver och vilken inställning som ändrar det.',
      description: 'Antagandena bakom stadssimulationen Micropolis: jobb, skatter, trafik, markvärde, föroreningar med mera, vad som överdrivs och vilken regel som ändrar det.',
    },
    tips: {
      title: 'Tips, vanliga frågor och medverkande',
      summary: 'Nybörjartips, felsökning, svar, support och de medverkande.',
      description:
        'Nybörjartips för Micropolis, svar på vanliga frågor, vad du gör när en stad går snett, var du får hjälp och vem som har gjort spelet.',
    },
  },
};
