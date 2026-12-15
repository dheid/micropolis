import { sitePath } from '../../site.config.mjs';

// The chapters of the player manual, in reading order: the hub page lists them, every chapter links to its neighbors.
export const CHAPTERS = [
  {
    href: sitePath('/manual/getting-started/'),
    title: 'Getting started',
    summary: 'Install, found or load a city, set the difficulty and build your first town.',
  },
  {
    href: sitePath('/manual/controls/'),
    title: 'Controls and interface',
    summary: 'Mouse, keyboard, the windows of the game and how to read them.',
  },
  {
    href: sitePath('/manual/mechanics/'),
    title: 'Goal and core mechanics',
    summary: 'Zones, power, roads, services, money, evaluation, and every tool with its cost.',
  },
  {
    href: sitePath('/manual/world/'),
    title: 'The world and its dangers',
    summary: 'Terrain, land value, pollution, crime, traffic, fire, disasters and the scenarios.',
  },
  {
    href: sitePath('/manual/tips/'),
    title: 'Tips, FAQ and credits',
    summary: 'Beginner tips, troubleshooting, answers, support and the credits.',
  },
];
