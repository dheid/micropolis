<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** A player takes a run back, with the deletion key whose hash was published with it. */
final class Removal
{
    public const MAX_BODY = 2_048;
    public const FIELD_COUNT = 2;

    private function __construct(
        private readonly string $id,
        #[\SensitiveParameter] private readonly string $secret,
    ) {
    }

    /** @param array<string, string> $fields */
    public static function from(array $fields): self
    {
        Fields::check($fields, ['id' => Fields::ID, 'secret' => Fields::HASH]);

        return new self($fields['id'], $fields['secret']);
    }

    /**
     * Deletes the run at once if it still waits and the key fits. The request is kept in every case: the
     * checker may have fetched the run before the game sent it once more, and it checks the key itself.
     *
     * @param int $asked how many requests of this kind the sender made within the hour
     */
    public function applyTo(State $state, int $asked): void
    {
        $key = $state->keyOfWaiting($this->id);
        $holdsKey = $key !== null && hash_equals($key, hash('sha256', $this->secret));
        $state->keepRemoval($this->id, $this->secret, $holdsKey, $asked);
        if ($holdsKey) {
            $state->drop($this->id);
        }
    }
}
