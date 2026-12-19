// The captions of the screenshots of the manual, per language; a caption also describes its picture.
export const CAPTIONS = {
  en: {
    newCity: 'The welcome window: found a city on a new map or open one.',
    window: 'The main window: tools on the left, the city in the middle, mini map and messages on the right.',
    sampleCities: 'The ready-made cities of the original game.',
    settings: 'The settings window.',
    scenario: 'The seven scenarios with their goals.',
  },
  bn: {
    newCity: 'স্বাগত উইন্ডো: নতুন মানচিত্রে শহর গড়ুন বা একটি শহর খুলুন।',
    window: 'মূল উইন্ডো: বাঁয়ে সরঞ্জাম, মাঝে শহর, ডানে ছোট মানচিত্র ও বার্তা।',
    sampleCities: 'মূল গেমের তৈরি শহরগুলো।',
    settings: 'সেটিংস উইন্ডো।',
    scenario: 'লক্ষ্যসহ সাতটি দৃশ্যপট।',
  },
  de: {
    newCity: 'Das Willkommensfenster: eine Stadt auf einer neuen Karte gründen oder eine öffnen.',
    window: 'Das Hauptfenster: links die Werkzeuge, in der Mitte die Stadt, rechts Minikarte und Meldungen.',
    sampleCities: 'Die fertigen Städte des Originalspiels.',
    settings: 'Das Einstellungsfenster.',
    scenario: 'Die sieben Szenarien mit ihren Zielen.',
  },
  es: {
    newCity: 'La ventana de bienvenida: funda una ciudad en un mapa nuevo o abre una.',
    window: 'La ventana principal: herramientas a la izquierda, la ciudad en el centro, minimapa y mensajes a la derecha.',
    sampleCities: 'Las ciudades ya construidas del juego original.',
    settings: 'La ventana de ajustes.',
    scenario: 'Los siete escenarios con sus objetivos.',
  },
  fr: {
    newCity: 'La fenêtre d’accueil : fondez une ville sur une nouvelle carte ou ouvrez-en une.',
    window: 'La fenêtre principale : les outils à gauche, la ville au centre, la mini-carte et les messages à droite.',
    sampleCities: 'Les villes toutes faites du jeu d’origine.',
    settings: 'La fenêtre des réglages.',
    scenario: 'Les sept scénarios et leurs objectifs.',
  },
  hi: {
    newCity: 'स्वागत विंडो: नए मानचित्र पर शहर बसाएँ या कोई शहर खोलें।',
    window: 'मुख्य विंडो: बाईं ओर औज़ार, बीच में शहर, दाईं ओर छोटा मानचित्र और संदेश।',
    sampleCities: 'मूल खेल के तैयार शहर।',
    settings: 'सेटिंग्स विंडो।',
    scenario: 'सात परिदृश्य और उनके लक्ष्य।',
  },
  ja: {
    newCity: 'ようこそ画面：新しいマップに都市を建てるか、都市を開きます。',
    window: 'メイン画面：左にツール、中央に都市、右にミニマップとメッセージ。',
    sampleCities: 'オリジナル版の完成済み都市。',
    settings: '設定画面。',
    scenario: '7つのシナリオとその目標。',
  },
  'pt-br': {
    newCity: 'A janela de boas-vindas: funde uma cidade em um mapa novo ou abra uma.',
    window: 'A janela principal: ferramentas à esquerda, a cidade no centro, minimapa e mensagens à direita.',
    sampleCities: 'As cidades prontas do jogo original.',
    settings: 'A janela de configurações.',
    scenario: 'Os sete cenários com seus objetivos.',
  },
  sv: {
    newCity: 'Välkomstfönstret: grunda en stad på en ny karta eller öppna en.',
    window: 'Huvudfönstret: verktygen till vänster, staden i mitten, minikarta och meddelanden till höger.',
    sampleCities: 'Originalspelets färdiga städer.',
    settings: 'Inställningsfönstret.',
    scenario: 'De sju scenarierna med sina mål.',
  },
  'zh-cn': {
    newCity: '欢迎窗口：在新地图上建立城市，或打开已有城市。',
    window: '主窗口：左侧是工具，中间是城市，右侧是小地图和消息。',
    sampleCities: '原版游戏的现成城市。',
    settings: '设置窗口。',
    scenario: '七个剧本及其目标。',
  },
};

// What the numbers on the picture of the main window stand for, in the order of MARKERS (windowMarkers.mjs). A language
// without an entry here shows the English legend.
export const LEGENDS = {
  en: ['Menus', 'Date, funds, last year’s result and population', 'Demand for residential, commercial and industrial zones', 'Pause and speed', 'Tools', 'The city map', 'The mini map', 'Messages'],
  de: ['Menüs', 'Datum, Kasse, Ergebnis des letzten Jahres und Einwohner', 'Nachfrage nach Wohn-, Gewerbe- und Industriegebieten', 'Pause und Geschwindigkeit', 'Werkzeuge', 'Die Stadtkarte', 'Die Minikarte', 'Meldungen'],
  es: ['Menús', 'Fecha, fondos, resultado del año pasado y población', 'Demanda de zonas residenciales, comerciales e industriales', 'Pausa y velocidad', 'Herramientas', 'El mapa de la ciudad', 'El minimapa', 'Mensajes'],
  fr: ['Menus', 'Date, fonds, résultat de l’an dernier et population', 'Demande de zones résidentielles, commerciales et industrielles', 'Pause et vitesse', 'Outils', 'La carte de la ville', 'La mini-carte', 'Messages'],
  ja: ['メニュー', '日付、資金、昨年の収支、人口', '住宅・商業・工業ゾーンの需要', '一時停止と速度', 'ツール', '街のマップ', 'ミニマップ', 'メッセージ'],
  'pt-br': ['Menus', 'Data, fundos, resultado do ano passado e população', 'Demanda por zonas residenciais, comerciais e industriais', 'Pausa e velocidade', 'Ferramentas', 'O mapa da cidade', 'O minimapa', 'Mensagens'],
  sv: ['Menyer', 'Datum, kassa, förra årets resultat och befolkning', 'Efterfrågan på bostads-, handels- och industrizoner', 'Paus och hastighet', 'Verktyg', 'Stadskartan', 'Minikartan', 'Meddelanden'],
  'zh-cn': ['菜单', '日期、资金、去年结余和人口', '住宅、商业和工业区的需求', '暂停和速度', '工具', '城市地图', '小地图', '消息'],
};
