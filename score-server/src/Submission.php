<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * A run that a player publishes (the fields are listed in README.md). Everything in it was written by
 * a stranger: only its form is checked here, the checker replays it.
 */
final class Submission
{
    /** The body holds the moves and less than 1,000 bytes beside them. */
    public const MAX_BODY = 1_500_000;
    public const FIELD_COUNT = 11;
    // 1 MiB as Base64 without padding
    private const MAX_MOVES = 1_398_102;
    private const MAX_VALUE = 2_147_483_647;

    // the path of the lists of a board: category, subject, mode and level
    private const BOARD = '(?:(?:after-(?:10|25|50)-years|race-to-(?:10|50|100)-000)/none'
        . '|scenario/(?!none/)[a-z][a-z0-9-]{0,47}'
        . '|weekly/[0-9]{4}-w[0-9]{2})'
        . '/(?:classic|modern)/(?:easy|medium|hard)';

    private const REQUIRED = [
        'protocol' => '1',
        'id' => Fields::ID,
        'key' => Fields::HASH,
        'game' => '(?:(?:0|[1-9][0-9]{0,3})\.){2}(?:0|[1-9][0-9]{0,3})',
        'board' => self::BOARD,
        'value' => '0|[1-9][0-9]{0,9}',
        // the numbers of the two words of the public name and its number
        'name' => '(?:(?:0|[1-9][0-9]{0,2})-){2}[1-9][0-9]{3}',
        'platform' => 'desktop|android',
        // a repeat of one character that gives nothing back, so that PCRE needs no memory for it
        'moves' => '[A-Za-z0-9_-]++',
    ];
    private const OPTIONAL = [
        'country' => '[A-Z]{2}',
        'group' => Fields::HASH,
    ];

    /** @param array<string, string> $fields */
    private function __construct(private readonly array $fields)
    {
    }

    /** @param array<string, string> $fields */
    public static function from(array $fields): self
    {
        // the size first, so that no pattern runs over a huge value
        if (strlen($fields['moves'] ?? '') > self::MAX_MOVES) {
            throw new Refusal(413);
        }
        Fields::check($fields, self::REQUIRED, self::OPTIONAL);
        // a single character after the groups of four is no Base64
        if ((int) $fields['value'] > self::MAX_VALUE || strlen($fields['moves']) % 4 === 1) {
            throw new Refusal(400);
        }

        return new self($fields);
    }

    public function keepIn(State $state, RateLimit $limit, int $now): void
    {
        $run = [];
        foreach (['id', 'key', 'game', 'board', 'value', 'name', 'platform', 'country', 'group'] as $name) {
            if (isset($this->fields[$name])) {
                $run[$name] = $this->fields[$name];
            }
        }
        $run['value'] = (int) $run['value'];
        // the lists of a week or a quarter need the day; the time of day would say more than that
        $run['day'] = gmdate('Y-m-d', $now);
        $run['moves'] = $this->fields['moves'];
        $state->keep($this->fields['id'], $run, $limit, $now);
    }
}
