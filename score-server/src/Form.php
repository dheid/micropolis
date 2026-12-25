<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * Reads the form of a request. PHP's own $_POST makes lists of names like id[] and silently keeps the
 * last of two fields with one name, so the body is read here.
 */
final class Form
{
    private const TYPE = 'application/x-www-form-urlencoded';

    /** Refuses what the headers alone tell is wrong, before anything of the body is read. */
    public static function check(int $maxBytes): void
    {
        if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
            header('Allow: POST');
            throw new Refusal(405);
        }
        // a header of its own, which a browser sends for a web page only if this server allowed it
        if (($_SERVER['HTTP_X_MICROPOLIS_SCORE'] ?? '') !== '1') {
            throw new Refusal(403);
        }
        if ((int) ($_SERVER['CONTENT_LENGTH'] ?? 0) > $maxBytes) {
            throw new Refusal(413);
        }
    }

    /**
     * @param int $maxBytes the largest body
     * @param int $maxFields the most fields
     * @return array<string, string> the values by name
     */
    public static function read(int $maxBytes, int $maxFields): array
    {
        $type = strtolower(trim(explode(';', $_SERVER['CONTENT_TYPE'] ?? '')[0]));
        if ($type !== self::TYPE || $_FILES !== []) {
            throw new Refusal(400);
        }
        // one byte more than allowed tells a body that is too large, also one without a length
        $body = (string) file_get_contents('php://input', length: $maxBytes + 1);
        if (strlen($body) > $maxBytes) {
            throw new Refusal(413);
        }

        return self::parse($body, $maxFields);
    }

    /** @return array<string, string> */
    private static function parse(string $body, int $maxFields): array
    {
        $fields = [];
        foreach (explode('&', $body, $maxFields + 1) as $pair) {
            $parts = explode('=', $pair, 2);
            $name = urldecode($parts[0]);
            if (count($parts) !== 2 || isset($fields[$name]) || count($fields) === $maxFields) {
                throw new Refusal(400);
            }
            $fields[$name] = urldecode($parts[1]);
        }

        return $fields;
    }
}
