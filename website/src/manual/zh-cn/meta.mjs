// The texts around the chapters of the manual that are not part of a chapter. Every language has the same keys
// (tests/manual.test.mjs); the chapter files next to this one hold the chapters themselves.
export default {
  name: '简体中文',
  htmlLang: 'zh-CN',
  trail: '手册',
  chaptersLabel: '章节',
  languagesLabel: '语言',
  hubTitle: 'Micropolis 手册',
  hubDescription:
    '面向新手的 Micropolis 简明指南：第一步、操作方式，以及城市模拟的规则、灾害、技巧和制作名单，均已对照游戏代码核实。',
  chapters: {
    'getting-started': {
      title: '快速入门',
      summary: '安装、建立或载入城市、设置难度，并建好你的第一座小镇。',
      description: '安装 Micropolis，建立或载入城市，选择难度，并在十分钟内建好你的第一座小镇。',
    },
    controls: {
      title: '操作与界面',
      summary: '鼠标、键盘、游戏中的各个窗口，以及如何看懂它们。',
      description:
        'Micropolis 的鼠标和键盘操作，以及主窗口、需求指示器、小地图、预算、评估和图表的介绍。',
    },
    mechanics: {
      title: '目标与核心机制',
      summary: '区域、电力、道路、服务、资金、评估，以及每种工具和它的造价。',
      description:
        'Micropolis 城市如何运转：目标、区域与需求、电力、道路、服务、税收与预算、评估、城市等级，以及每种工具的造价。已对照游戏代码核实。',
    },
    world: {
      title: '世界与灾害',
      summary: '地形、地价、污染、犯罪、交通、火灾、灾害和各个情景。',
      description:
        'Micropolis 中的地形、地价、污染、犯罪、交通、火灾和灾害，以及每个情景里会发生什么。已对照游戏代码核实。',
    },
    'modern-mode': {
      title: '现代模式及其效果',
      summary: '现代模式的光照、阴影、水面、火焰等地图效果，以及如何开关它们。',
      description:
        'Micropolis 现代模式的地图效果：随时钟变化的光照、阴影、水面、火灾和灾难效果、效果质量、哪些需要显卡、照片模式和动态标题画面。',
    },
    'how-it-thinks': {
      title: '模型如何思考',
      summary: '模拟做了哪些假设、哪里有所夸张，以及哪个开关可以改变它。',
      description: 'Micropolis 城市模拟背后的假设：就业、税收、交通、地价、污染等，哪些被夸大了，以及哪条规则可以改变它。',
    },
    tips: {
      title: '技巧、常见问题与制作名单',
      summary: '新手技巧、故障排查、问答、支持渠道和制作名单。',
      description:
        'Micropolis 的新手技巧、常见问题解答、城市出问题时怎么办、去哪里获得帮助，以及游戏的制作者。',
    },
  },
};
