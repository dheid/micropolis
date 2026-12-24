package micropolisj.presentation.playtest.answer.rule;

import micropolisj.gameplay.setting.CityRule;

/** A switched rule of the modern mode. */
public record RuleChange(CityRule rule, boolean enabled) {}
