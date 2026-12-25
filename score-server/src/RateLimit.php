<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * Counts the requests of each sender within an hour and the runs kept within a day, in
 * state/limits.json. A sender is a keyed hash of its network, with a random key: no address is stored.
 *
 * The file is replaced as a whole, so it can be read without the lock: a request that is refused
 * neither waits for others nor writes anything.
 */
final class RateLimit
{
    private const HOUR = 3_600;
    private const DAY = 86_400;
    // an entry of a sender: since when it is counted, the two counts, and 1 for the checker
    private const SINCE = 0;
    private const SUBMISSIONS = 1;
    private const OTHERS = 2;
    private const CHECKER = 3;

    public function __construct(private readonly string $folder, private readonly Settings $settings)
    {
    }

    /** Refuses with 503 when as many runs were kept within a day as there may be. */
    public function requireRoomToday(int $now): void
    {
        $this->refuseFullDay($this->read($now));
    }

    /** Counts a run that is about to be kept. */
    public function countRun(int $now): void
    {
        $this->change($now, function (array &$state) use ($now): void {
            $this->refuseFullDay($state);
            $state['day'][] = $now;
        });
    }

    /** Counts a submission of a sender, or refuses it: 429 beyond its limit, 503 with too many senders. */
    public function countSubmission(string $sender, int $now): void
    {
        $this->count($sender, $now, self::SUBMISSIONS, $this->settings->submissionsPerHour);
    }

    /** Like countSubmission() for any other request; returns how many the sender made within the hour. */
    public function countOther(string $sender, int $now): int
    {
        return $this->count($sender, $now, self::OTHERS, $this->settings->requestsPerHour);
    }

    /**
     * Whether a request that claims to be signed is refused before its body is read. Never for an
     * address from which the checker signed a request within the hour.
     */
    public function blocksUnverified(string $sender, int $now): bool
    {
        $state = $this->read($now);
        $entry = $state['senders'][self::hash($sender, $state)] ?? null;
        if ($entry === null) {
            return count($state['senders']) >= $this->settings->senders;
        }

        return $entry[self::CHECKER] !== 1 && $entry[self::OTHERS] >= $this->settings->requestsPerHour;
    }

    /**
     * Remembers the address of the checker, whose signature was right. It is remembered however many
     * senders there are, and a failure here does not refuse its request. Writing the file also forgets
     * what is older than it counts.
     */
    public function trust(string $sender, int $now): void
    {
        try {
            $this->change($now, static function (array &$state) use ($sender, $now): void {
                $state['senders'][self::hash($sender, $state)] = [$now, 0, 0, 1];
            });
        } catch (\RuntimeException $failure) {
            error_log('Score server: cannot remember the checker: ' . $failure::class);
        }
    }

    private function count(string $sender, int $now, int $kind, int $limit): int
    {
        // first without the lock, so that a refusal costs little and waits for nobody
        $this->refuseBeyond($this->read($now), $sender, $kind, $limit);

        return $this->change($now, function (array &$state) use ($sender, $now, $kind, $limit): int {
            $this->refuseBeyond($state, $sender, $kind, $limit);
            $hash = self::hash($sender, $state);
            $entry = $state['senders'][$hash] ?? [$now, 0, 0, 0];
            $entry[$kind]++;
            $state['senders'][$hash] = $entry;

            return $entry[$kind];
        });
    }

    /** @param array<string, mixed> $state */
    private function refuseBeyond(array $state, string $sender, int $kind, int $limit): void
    {
        $entry = $state['senders'][self::hash($sender, $state)] ?? null;
        if (($entry[$kind] ?? 0) >= $limit) {
            throw new Refusal(429);
        }
        if ($entry === null && count($state['senders']) >= $this->settings->senders) {
            throw new Refusal(503);
        }
    }

    /** @param array<string, mixed> $state */
    private function refuseFullDay(array $state): void
    {
        if (count($state['day']) >= $this->settings->submissionsPerDay) {
            throw new Refusal(503);
        }
    }

    /** @param array<string, mixed> $state */
    private static function hash(string $sender, array $state): string
    {
        return substr(hash_hmac('sha256', $sender, $state['key']), 0, 32);
    }

    /**
     * Changes the file under its lock; nothing is written if the change throws.
     *
     * @template T
     * @param \Closure(array<string, mixed>&): T $change
     * @return T
     */
    private function change(int $now, \Closure $change): mixed
    {
        return Lock::around("$this->folder/limits.lock", function () use ($now, $change): mixed {
            $state = $this->read($now);
            $result = $change($state);
            AtomicFile::write("$this->folder/limits.json", json_encode($state, JSON_THROW_ON_ERROR), 0600, 0700);

            return $result;
        });
    }

    /** @return array{key: string, day: list<int>, senders: array<string, list<int>>} what still counts */
    private function read(int $now): array
    {
        $json = @file_get_contents("$this->folder/limits.json");
        // a missing file, or a damaged one, counts nothing
        $state = $json === false ? null : json_decode($json, true);
        $senders = array_filter(
            $state['senders'] ?? [],
            static fn (array $entry): bool => $entry[self::SINCE] > $now - self::HOUR,
        );

        return [
            // a new key once nobody is remembered, so that old hashes cannot be compared with new ones
            'key' => $senders === [] ? bin2hex(random_bytes(32)) : $state['key'],
            'day' => array_values(array_filter(
                $state['day'] ?? [],
                static fn (int $time): bool => $time > $now - self::DAY,
            )),
            'senders' => $senders,
        ];
    }
}
