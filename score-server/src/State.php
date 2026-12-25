<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * The files of the server, in state/ and out of reach of the web: the runs and the requests for removal
 * that wait for the checker, and the backup of its entries. Only the account of PHP may read them, and a file appears as a whole or not at all.
 */
final class State
{
    // what fits into a request of PHP with the post_max_size of 6M that README.md asks for
    public const MAX_BACKUP = 6_000_000;

    // the room that a small file takes on a disk; counted so for requests for removal, which need no look
    private const BLOCK = 4_096;
    private const KEPT_SECONDS = 30 * 86_400;
    // no request writes a file for an hour: a temporary name that old was left by one that was killed
    private const LEFT_SECONDS = 3_600;
    // how many requests for removal a sender may make within an hour and still use the last quarter
    private const FIRST_REQUESTS = 3;

    public function __construct(private readonly string $folder, private readonly Settings $settings)
    {
    }

    /** The switch: while the file state/closed is there, players can send nothing. */
    public function refuseWhenClosed(): void
    {
        if (is_file("$this->folder/closed")) {
            throw new Refusal(503);
        }
    }

    /** The file of the waiting run of an id that passed Fields::ID. */
    private function pending(string $id): string
    {
        return "$this->folder/pending/$id.json";
    }

    /**
     * Keeps a run until the checker fetches it. One that already waits under this id stays as it is.
     * Refuses with 503 when as many runs wait, or as many were kept today, or the folder holds as much,
     * as there may be.
     *
     * @param array<string, int|string> $run
     */
    public function keep(string $id, array $run, RateLimit $limit, int $now): void
    {
        $this->locked(function () use ($id, $run, $limit, $now): void {
            if (is_file($this->pending($id))) {
                return;
            }
            $json = self::json($run);
            $waiting = count($this->names('pending', '~\A' . Fields::ID . '\.json\z~'));
            if ($waiting >= $this->settings->waitingRuns || $this->bytes() + strlen($json) > $this->settings->stateBytes) {
                throw new Refusal(503);
            }
            $limit->countRun($now);
            AtomicFile::write($this->pending($id), $json, 0600, 0700);
        });
    }

    /** The hash of the deletion key of the run that waits under this id, null if none waits. */
    public function keyOfWaiting(string $id): ?string
    {
        $json = @file_get_contents($this->pending($id));

        return $json === false ? null : json_decode($json, true, flags: JSON_THROW_ON_ERROR)['key'];
    }

    /** Deletes a waiting run. */
    public function drop(string $id): void
    {
        AtomicFile::delete($this->pending($id));
    }

    /**
     * Keeps a request for removal. Its name holds the secret's hash, so that no request can replace
     * one with another key: ids are public, and anybody can ask to remove any of them. A repeated
     * request stays as it is and keeps its place in the line.
     *
     * The requests are limited in number, and the last quarter is for senders that ask little, so that
     * a few senders cannot fill all. One that holds the key of a waiting run is always kept: each needs a
     * run that was taken, so the limit of a day holds for them too.
     *
     * @param bool $holdsKey whether the secret is the key of the run that waits under this id
     * @param int $asked how many requests of this kind the sender made within the hour
     */
    public function keepRemoval(string $id, #[\SensitiveParameter] string $secret, bool $holdsKey, int $asked): void
    {
        $this->locked(function () use ($id, $secret, $holdsKey, $asked): void {
            $path = $this->removal($id, hash('sha256', $secret));
            if (is_file($path)) {
                return;
            }
            $kept = count($this->names('deletions', '~\.json\z~'));
            $most = $this->settings->removalRequests;
            if (!$holdsKey && ($kept >= $most || ($kept * 4 >= $most * 3 && $asked > self::FIRST_REQUESTS))) {
                throw new Refusal(503);
            }
            AtomicFile::write($path, self::json(['id' => $id, 'secret' => $secret]), 0600, 0700);
        });
    }

    /** Removes runs that waited 30 days, and files left by requests that were killed. */
    public function removeOld(int $now): void
    {
        foreach ($this->names('pending', '~\A' . Fields::ID . '\.json\z~') as $name) {
            $path = "$this->folder/pending/$name";
            $written = @filemtime($path);
            if ($written !== false && $written < $now - self::KEPT_SECONDS) {
                AtomicFile::delete($path);
            }
        }
        foreach (['', '/pending', '/deletions'] as $folder) {
            AtomicFile::removeLeftovers($this->folder . $folder, $now - self::LEFT_SECONDS);
        }
    }

    /** The waiting run of an id as it is kept, null if none waits. */
    public function waitingRun(string $id): ?string
    {
        $json = @file_get_contents($this->pending($id));
        if ($json === false && is_file($this->pending($id))) {
            throw new \RuntimeException('Cannot read a file of the state');
        }

        return $json === false ? null : $json;
    }

    /** @return list<string> the ids of the runs that wait, the oldest first */
    public function waitingIds(int $limit): array
    {
        $names = $this->oldest('pending', '~\A' . Fields::ID . '\.json\z~', $limit);

        return array_map(static fn (string $name): string => substr($name, 0, -strlen('.json')), $names);
    }

    /** @return list<array{id: string, secret: string}> the requests for removal, the oldest first */
    public function removals(int $limit): array
    {
        $pattern = '~\A' . Fields::ID . '\.' . Fields::HASH . '\.json\z~';

        return array_map(
            fn (string $name): array => json_decode(
                (string) file_get_contents("$this->folder/deletions/$name"),
                true,
                flags: JSON_THROW_ON_ERROR,
            ),
            $this->oldest('deletions', $pattern, $limit),
        );
    }

    /**
     * Deletes a waiting run that the checker has finished, if it is still the one it fetched. A player
     * may have removed it and sent it again meanwhile: that one stays.
     *
     * @param string $hash SHA-256 of the run as waitingRun() gave it
     */
    public function finishRun(string $id, string $hash): void
    {
        $run = $this->waitingRun($id);
        if ($run !== null && hash_equals(hash('sha256', $run), $hash)) {
            $this->drop($id);
        }
    }

    /** Deletes the request for removal with this hash of its secret. */
    public function finishRemoval(string $id, string $hash): void
    {
        AtomicFile::delete($this->removal($id, $hash));
    }

    /**
     * Takes the time of a signed request if it is later than that of the last one taken, and keeps it.
     * Under a lock, so that of two equal requests at the same time only one gets through.
     */
    public function accept(int $time): bool
    {
        return Lock::around("$this->folder/request.lock", function () use ($time): bool {
            $path = "$this->folder/last-request";
            $last = is_file($path) ? file_get_contents($path) : '0';
            // without the last time, an old request could pass: better none at all
            if ($last === false || preg_match('~\A[0-9]{1,13}\z~', $last) !== 1) {
                throw new \RuntimeException('Damaged time of the last request');
            }
            if ($time <= (int) $last) {
                return false;
            }
            AtomicFile::write($path, (string) $time, 0600, 0700);

            return true;
        });
    }

    /**
     * Keeps the backup of the entries in place of the one before. It is encrypted for the operator, so
     * nothing here can look into it, and no script gives it out.
     */
    public function keepBackup(string $encrypted): void
    {
        // the checker never means nothing: this would only lose the one before
        if ($encrypted === '') {
            throw new Refusal(400);
        }
        AtomicFile::write("$this->folder/entries.gpg", $encrypted, 0600, 0700);
    }

    /** Runs a task while no other request keeps a file. */
    private function locked(\Closure $task): void
    {
        Lock::around("$this->folder/state.lock", $task);
    }

    /** The room that waiting runs, with those being written, and requests for removal take. */
    private function bytes(): int
    {
        $bytes = self::BLOCK * count($this->names('deletions', '~\.json\z~'));
        foreach ($this->names('pending', '~\A[^.]|\A\.new-~') as $name) {
            $bytes += (int) @filesize("$this->folder/pending/$name");
        }

        return $bytes;
    }

    /** @return list<string> the names in a folder of the state that match */
    private function names(string $folder, string $pattern): array
    {
        $path = "$this->folder/$folder";
        $names = is_dir($path) ? scandir($path) : [];
        if ($names === false) {
            throw new \RuntimeException('Cannot list the state');
        }

        return array_values(preg_grep($pattern, $names));
    }

    /** The file of a request for removal; both parts passed Fields. */
    private function removal(string $id, string $hash): string
    {
        return "$this->folder/deletions/$id.$hash.json";
    }

    /** @return list<string> the names of the files that match, the oldest first */
    private function oldest(string $folder, string $pattern, int $limit): array
    {
        $path = "$this->folder/$folder";
        $ages = [];
        foreach ($this->names($folder, $pattern) as $name) {
            // false if a player removed the run in between
            $age = @filemtime("$path/$name");
            if ($age !== false) {
                $ages[$name] = $age;
            }
        }
        // a stable sort: files of the same second stay in the order of their names
        asort($ages);

        return array_slice(array_keys($ages), 0, $limit);
    }

    /** @param array<string, int|string> $content */
    private static function json(array $content): string
    {
        return json_encode($content, JSON_THROW_ON_ERROR | JSON_UNESCAPED_SLASHES);
    }
}
