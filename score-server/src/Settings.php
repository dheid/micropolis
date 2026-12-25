<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * The limits against floods and a full disk (README.md). config.php beside public/ may change any of
 * them; without it these values hold.
 */
final class Settings
{
    public function __construct(
        public readonly int $submissionsPerHour = 20,
        public readonly int $requestsPerHour = 60,
        public readonly int $submissionsPerDay = 1_000,
        public readonly int $waitingRuns = 500,
        public readonly int $stateBytes = 200_000_000,
        public readonly int $removalRequests = 2_000,
        public readonly int $senders = 10_000,
    ) {
    }

    /** A wrong name or value in config.php refuses every request, instead of leaving a limit that nobody meant. */
    public static function load(): self
    {
        $values = is_file(__DIR__ . '/../config.php') ? (require __DIR__ . '/../config.php') : [];
        $settings = new self(...$values);
        if (min((array) $settings) < 0) {
            throw new \RuntimeException('A negative limit in config.php');
        }

        return $settings;
    }
}
