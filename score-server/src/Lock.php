<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** Runs a task while no other request holds the same lock. */
final class Lock
{
    // a request that waits holds a process that other sites need too, so it gives up soon
    private const WAIT_SECONDS = 2.0;

    /**
     * @template T
     * @param \Closure(): T $task
     * @return T
     * @throws Refusal 503 if the lock is not free after two seconds
     */
    public static function around(string $file, \Closure $task): mixed
    {
        umask(0077);
        AtomicFile::makeFolder(dirname($file), 0700);
        $lock = fopen($file, 'c');
        if ($lock === false) {
            throw new \RuntimeException('Cannot open a lock');
        }
        try {
            $end = microtime(true) + self::WAIT_SECONDS;
            while (!flock($lock, LOCK_EX | LOCK_NB)) {
                if (microtime(true) >= $end) {
                    throw new Refusal(503);
                }
                usleep(random_int(1_000, 5_000));
            }

            return $task();
        } finally {
            fclose($lock);
        }
    }
}
