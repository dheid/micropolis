// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: '日本語',
  htmlLang: 'ja',
  trail: 'マニュアル',
  chaptersLabel: '章',
  languagesLabel: '言語',
  hubTitle: 'Micropolis マニュアル',
  hubDescription:
    'Micropolis の初心者向けガイド。はじめの一歩、操作方法、都市シミュレーションのルール、災害、ヒント、クレジットを、ゲームのコードで確認した内容でまとめています。',
  chapters: {
    'getting-started': {
      title: 'はじめに',
      summary: 'インストール、都市の建設と読み込み、難易度の選択、最初の町づくり。',
      description: 'Micropolis をインストールし、都市を建設または読み込み、難易度を選んで、10分で最初の町をつくります。',
    },
    controls: {
      title: '操作と画面',
      summary: 'マウス、キーボード、ゲームの各ウィンドウとその見方。',
      description:
        'Micropolis のマウスとキーボードの操作、そしてメインウィンドウ、需要インジケーター、ミニマップ、予算、評価、グラフの案内です。',
    },
    mechanics: {
      title: '目標と基本のしくみ',
      summary: '区画、電力、道路、サービス、お金、評価、そして全ツールの費用。',
      description:
        'Micropolis の都市のしくみ：目標、区画と需要、電力、道路、サービス、税金と予算、評価、都市の区分、全ツールの費用。ゲームのコードで確認済みです。',
    },
    world: {
      title: '世界と災害',
      summary: '地形、地価、公害、犯罪、交通、火災、災害、そしてシナリオ。',
      description:
        'Micropolis の地形、地価、公害、犯罪、交通、火災、災害と、各シナリオで起きること。ゲームのコードで確認済みです。',
    },
    'modern-mode': {
      title: 'モダンモードとその効果',
      summary: '光、影、水、火など、モダンモードのマップ効果と、その切り替え方。',
      description:
        'Micropolis のモダンモードのマップ効果：時計に合わせた光、影、水、火や災害の効果、効果の品質、グラフィックカードが必要なもの、フォトモード、動くタイトル画面。',
    },
    'how-it-thinks': {
      title: 'モデルの考え方',
      summary: 'シミュレーションの前提、誇張されている点、それを変えるスイッチ。',
      description: 'Micropolisの都市シミュレーションの前提（仕事、税金、交通、地価、汚染など）と、誇張されている点、それを変えるルールを説明します。',
    },
    tips: {
      title: 'ヒント、よくある質問、クレジット',
      summary: '初心者のヒント、困ったときの対処、質問への回答、サポート、クレジット。',
      description:
        'Micropolis の初心者向けヒント、よくある質問への回答、都市がうまくいかないときの対処、助けを得られる場所、そしてゲームの作者について。',
    },
  },
};
