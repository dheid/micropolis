// The presentation of the game without a UI toolkit: what a front end shows, stores and asks,
// whatever draws it. ClientArchitectureTest keeps every UI toolkit out of it.
module micropolis.presentation.client {
  requires com.google.common;
  requires com.fasterxml.jackson.annotation;
  requires org.jgrapht.core;
  requires org.slf4j;
  requires tools.jackson.databind;
  requires micropolis.gameplay;
  requires static lombok;
  requires static org.jspecify;

  exports micropolisj.presentation.client.ambience;
  exports micropolisj.presentation.client.audio;
  exports micropolisj.presentation.client.bestcity;
  exports micropolisj.presentation.client.budget;
  exports micropolisj.presentation.client.chalk;
  exports micropolisj.presentation.client.chronicle;
  exports micropolisj.presentation.client.demand;
  exports micropolisj.presentation.client.district;
  exports micropolisj.presentation.client.evaluation;
  exports micropolisj.presentation.client.game;
  exports micropolisj.presentation.client.goal;
  exports micropolisj.presentation.client.graph;
  exports micropolisj.presentation.client.hint;
  exports micropolisj.presentation.client.history;
  exports micropolisj.presentation.client.keys;
  exports micropolisj.presentation.client.loop;
  exports micropolisj.presentation.client.map;
  exports micropolisj.presentation.client.maplook;
  exports micropolisj.presentation.client.maplook.light;
  exports micropolisj.presentation.client.menu;
  exports micropolisj.presentation.client.minimap;
  exports micropolisj.presentation.client.mod;
  exports micropolisj.presentation.client.music;
  exports micropolisj.presentation.client.sidepanel;
  exports micropolisj.presentation.client.network;
  exports micropolisj.presentation.client.newcity;
  exports micropolisj.presentation.client.pie;
  exports micropolisj.presentation.client.power;
  exports micropolisj.presentation.client.notification;
  exports micropolisj.presentation.client.particle;
  exports micropolisj.presentation.client.persistence;
  exports micropolisj.presentation.client.prompt;
  exports micropolisj.presentation.client.query;
  exports micropolisj.presentation.client.report;
  exports micropolisj.presentation.client.rules;
  exports micropolisj.presentation.client.sample;
  exports micropolisj.presentation.client.scenario;
  exports micropolisj.presentation.client.score;
  exports micropolisj.presentation.client.score.accepting;
  exports micropolisj.presentation.client.score.announcing;
  exports micropolisj.presentation.client.score.challenge;
  exports micropolisj.presentation.client.score.comparing;
  exports micropolisj.presentation.client.score.keeping;
  exports micropolisj.presentation.client.score.listing;
  exports micropolisj.presentation.client.score.online;
  exports micropolisj.presentation.client.score.profile;
  exports micropolisj.presentation.client.score.publishing;
  exports micropolisj.presentation.client.score.reading;
  exports micropolisj.presentation.client.score.recording;
  exports micropolisj.presentation.client.score.sector;
  exports micropolisj.presentation.client.score.sharing;
  exports micropolisj.presentation.client.score.standing;
  exports micropolisj.presentation.client.score.weekly;
  exports micropolisj.presentation.client.secret;
  exports micropolisj.presentation.client.setting;
  exports micropolisj.presentation.client.status;
  exports micropolisj.presentation.client.settingspanel;
  exports micropolisj.presentation.client.text;
  exports micropolisj.presentation.client.tool;
  exports micropolisj.presentation.client.update;
  exports micropolisj.presentation.client.maplook.terrain;
  exports micropolisj.presentation.client.maplook.motion;
  exports micropolisj.presentation.client.maplook.motion.curve;
  exports micropolisj.presentation.client.maplook.zone;
  exports micropolisj.presentation.client.maplook.effect;
  exports micropolisj.presentation.client.photo;
  exports micropolisj.presentation.client.title;
  exports micropolisj.presentation.client.tutorial;
  exports micropolisj.presentation.client.tutorial.lesson;

  // Jackson reads the manifests of mods into records
  opens micropolisj.presentation.client.mod to
      tools.jackson.databind;

  // Jackson reads and writes the file of the local highscores
  opens micropolisj.presentation.client.score to
      tools.jackson.databind;

  // Jackson reads and writes the files of the online lists
  opens micropolisj.presentation.client.score.online to
      tools.jackson.databind;

  // Jackson reads the answer of GitHub into the records of the check
  opens micropolisj.presentation.client.update to
      tools.jackson.databind;
}
