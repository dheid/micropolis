<?php

declare(strict_types=1);

namespace Micropolis\Report;

/** A checked report. Everything in it was written by a stranger, so it is only passed on, never run or shown. */
final class Report
{
    private const MAX_TITLE = 400;
    private const MAX_TEXT = 200_000;
    private const MAX_PICTURE = 3_500_000;
    private const MAX_CITY = 1_000_000;
    // the classic layout of a city file (docs/SAVE_FORMAT.md)
    private const MIN_CITY = 27_120;

    private function __construct(
        public readonly string $title,
        public readonly string $text,
        public readonly string $reply,
        public readonly string $picture,
        public readonly string $city,
    ) {
    }

    /** @param array<mixed> $fields the fields of the request; files are Base64 with the URL alphabet */
    public static function from(array $fields): self
    {
        $text = self::text($fields, 'text', self::MAX_TEXT);
        if (trim($text) === '') {
            throw new Refusal(400, 'no text');
        }
        $reply = self::text($fields, 'reply', self::MAX_TITLE);
        if ($reply !== '' && filter_var($reply, FILTER_VALIDATE_EMAIL) === false) {
            throw new Refusal(400, 'invalid reply address');
        }
        $picture = self::file($fields, 'picture', self::MAX_PICTURE);
        if ($picture !== '' && (@getimagesizefromstring($picture)[2] ?? null) !== IMAGETYPE_PNG) {
            throw new Refusal(400, 'the picture is no PNG');
        }
        $city = self::file($fields, 'city', self::MAX_CITY);
        if ($city !== '' && strlen($city) < self::MIN_CITY) {
            throw new Refusal(400, 'the city is no city file');
        }
        $title = preg_replace('/\s+/u', ' ', self::text($fields, 'title', self::MAX_TITLE));

        return new self(trim((string) $title), $text, $reply, $picture, $city);
    }

    /** @param array<mixed> $fields */
    private static function text(array $fields, string $name, int $limit): string
    {
        $value = $fields[$name] ?? '';
        if (!is_string($value) || preg_match('//u', $value) !== 1) {
            throw new Refusal(400, "$name is no text");
        }
        if (strlen($value) > $limit) {
            throw new Refusal(413, "$name is too long");
        }

        return $value;
    }

    /** @param array<mixed> $fields */
    private static function file(array $fields, string $name, int $limit): string
    {
        $encoded = self::text($fields, $name, intdiv($limit * 4, 3) + 4);
        $bytes = base64_decode(strtr($encoded, '-_', '+/'), true);
        if ($bytes === false) {
            throw new Refusal(400, "$name is no Base64");
        }

        return $bytes;
    }
}
