<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** Holds the fields of a request against the patterns of their values. */
final class Fields
{
    /** A UUID in small letters. Only an id of this form ever becomes part of a file name. */
    public const ID = '[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}';
    /** 32 bytes as hex digits: a SHA-256 or a deletion key. */
    public const HASH = '[0-9a-f]{64}';

    /**
     * Refuses a missing field, an unknown one and a value that does not match as a whole.
     *
     * @param array<string, string> $fields
     * @param array<string, string> $required the pattern of each field
     * @param array<string, string> $optional the pattern of each field that may be left out
     */
    public static function check(array $fields, array $required, array $optional = []): void
    {
        $patterns = $required + $optional;
        if (array_diff_key($required, $fields) !== [] || array_diff_key($fields, $patterns) !== []) {
            throw new Refusal(400);
        }
        foreach ($fields as $name => $value) {
            if (preg_match('~\A(?:' . $patterns[$name] . ')\z~', $value) !== 1) {
                throw new Refusal(400);
            }
        }
    }
}
