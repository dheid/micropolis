<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * What the checker changes with one request of store.php (README.md): lists to store, lists to remove
 * and what is finished. It is signed, and still every part is checked before the first file is written.
 */
final class Change
{
    public const MAX_BODY = 6_000_000;

    private const MAX_TEXT = 1_000_000;
    // up to seven folders and a file, all of small letters, digits and '-': no way out, and only *.json; beside
    // the folders only the sign of life of the checker
    private const PATH = '~\A(?:(?:[a-z0-9-]{1,48}/){1,7}[a-z0-9-]{1,48}|alive)\.json\z~';

    /**
     * @param array<string, string> $files the text of each list by its path
     * @param list<string> $remove
     * @param list<array<string, string>> $runs id and hash of each finished run
     * @param list<array<string, string>> $removals id and hash of each finished request for removal
     */
    private function __construct(
        private readonly array $files,
        private readonly array $remove,
        private readonly array $runs,
        private readonly array $removals,
    ) {
    }

    public static function from(string $json): self
    {
        try {
            $change = json_decode($json, false, 8, JSON_THROW_ON_ERROR);
            [$files, $remove, $done] = self::members($change, ['files', 'remove', 'done']);
            [$runs, $removals] = self::members($done, ['runs', 'removals']);

            $texts = [];
            foreach (self::listOf($files) as $file) {
                [$path, $text] = self::members($file, ['path', 'text']);
                $path = self::path($path);
                if (isset($texts[$path]) || !is_string($text) || strlen($text) > self::MAX_TEXT) {
                    throw new Refusal(400);
                }
                // throws for a text that is no JSON
                json_decode($text, flags: JSON_THROW_ON_ERROR);
                $texts[$path] = $text;
            }
        } catch (\JsonException) {
            throw new Refusal(400);
        }
        $gone = array_map(self::path(...), self::listOf($remove));
        if (count(array_unique($gone)) !== count($gone) || array_intersect_key(array_flip($gone), $texts) !== []) {
            throw new Refusal(400);
        }

        return new self($texts, $gone, self::finished($runs), self::finished($removals));
    }

    /**
     * Stores the lists, then removes, then finishes. A request that ends halfway has finished nothing
     * unless all lists are as it says, so the checker sends it again.
     */
    public function applyTo(Lists $lists, State $state): void
    {
        // before the first file, so that a link leaves everything as it is
        $lists->refuseLinks([...array_keys($this->files), ...$this->remove]);
        foreach ($this->files as $path => $text) {
            $lists->store($path, $text);
        }
        foreach ($this->remove as $path) {
            $lists->remove($path);
        }
        foreach ($this->runs as ['id' => $id, 'hash' => $hash]) {
            $state->finishRun($id, $hash);
        }
        foreach ($this->removals as ['id' => $id, 'hash' => $hash]) {
            $state->finishRemoval($id, $hash);
        }
    }

    /**
     * The values of an object that has exactly these members.
     *
     * @param list<string> $names
     * @return list<mixed>
     */
    private static function members(mixed $object, array $names): array
    {
        if (!$object instanceof \stdClass) {
            throw new Refusal(400);
        }
        $members = (array) $object;
        if (count($members) !== count($names)) {
            throw new Refusal(400);
        }

        return array_map(
            static fn (string $name): mixed => array_key_exists($name, $members)
                ? $members[$name]
                : throw new Refusal(400),
            $names,
        );
    }

    /** @return list<mixed> */
    private static function listOf(mixed $value): array
    {
        // an object is a stdClass here, so every array was a list
        return is_array($value) ? $value : throw new Refusal(400);
    }

    private static function path(mixed $path): string
    {
        if (!is_string($path) || preg_match(self::PATH, $path) !== 1) {
            throw new Refusal(400);
        }

        return $path;
    }

    /** @return list<array<string, string>> */
    private static function finished(mixed $list): array
    {
        return array_map(static function (mixed $entry): array {
            [$id, $hash] = self::members($entry, ['id', 'hash']);
            if (!is_string($id) || !is_string($hash)) {
                throw new Refusal(400);
            }
            $fields = ['id' => $id, 'hash' => $hash];
            Fields::check($fields, ['id' => Fields::ID, 'hash' => Fields::HASH]);

            return $fields;
        }, self::listOf($list));
    }
}
