<?php

declare(strict_types=1);

namespace Micropolis\Report;

/**
 * Limits the reports of one sender per hour and of all senders per day. Senders are kept as a keyed
 * hash of their address, which the first report after an hour removes.
 */
final class RateLimit
{
    private const HOUR = 3600;
    private const DAY = 86_400;

    public function __construct(
        private readonly string $folder,
        private readonly int $perSender,
        private readonly int $perDay,
    ) {
    }

    /** Counts a report, or refuses it when there were too many. */
    public function count(string $address, int $now): void
    {
        if (!is_dir($this->folder)) {
            mkdir($this->folder, 0700, true);
        }
        $file = fopen($this->folder . '/limits.json', 'c+');
        if ($file === false || !flock($file, LOCK_EX)) {
            throw new \RuntimeException('Cannot open the state file');
        }
        try {
            $state = json_decode((string) stream_get_contents($file), true) ?: [];
            $day = self::since($state['day'] ?? [], $now - self::DAY);
            $senders = array_filter(array_map(
                static fn (array $times): array => self::since($times, $now - self::HOUR),
                $state['senders'] ?? [],
            ));
            // a new key once nobody is remembered, so that old hashes cannot be compared with new ones
            $key = $senders === [] ? bin2hex(random_bytes(32)) : $state['key'];
            $sender = hash_hmac('sha256', self::network($address), $key);

            $refused = count($day) >= $this->perDay
                || count($senders[$sender] ?? []) >= $this->perSender;
            if (!$refused) {
                $day[] = $now;
                $senders[$sender][] = $now;
            }
            ftruncate($file, 0);
            rewind($file);
            fwrite($file, json_encode(
                ['key' => $key, 'day' => $day, 'senders' => $senders],
                JSON_THROW_ON_ERROR,
            ));
        } finally {
            fclose($file);
        }
        if ($refused) {
            throw new Refusal(429, 'too many reports');
        }
    }

    /**
     * @param array<int> $times
     * @return list<int>
     */
    private static function since(array $times, int $start): array
    {
        return array_values(array_filter($times, static fn (int $time): bool => $time > $start));
    }

    /** One household has a whole /64 network of IPv6 addresses, so it counts as one sender. */
    private static function network(string $address): string
    {
        $bytes = inet_pton($address);

        return $bytes !== false && strlen($bytes) === 16 ? substr($bytes, 0, 8) : $address;
    }
}
