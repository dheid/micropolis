<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * The files of the server, in state/ and out of reach of the web: the runs and the requests for removal
 * that wait for the checker. Only the account of PHP may read them, and a file appears as a whole or not at all.
 */
final class State
{
    public function __construct(private readonly string $folder)
    {
    }

    /** The file of the waiting run of an id that passed Fields::ID. */
    private function pending(string $id): string
    {
        return "$this->folder/pending/$id.json";
    }

    /**
     * Keeps a run until the checker fetches it. One that already waits under this id stays as it is.
     *
     * @param array<string, int|string> $run
     */
    public function keep(string $id, array $run): void
    {
        if (!is_file($this->pending($id))) {
            $this->write($this->pending($id), $run);
        }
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
     */
    public function keepRemoval(string $id, #[\SensitiveParameter] string $secret): void
    {
        $path = $this->removal($id, hash('sha256', $secret));
        if (!is_file($path)) {
            $this->write($path, ['id' => $id, 'secret' => $secret]);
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
        umask(0077);
        AtomicFile::makeFolder($this->folder, 0700);
        $lock = fopen("$this->folder/request.lock", 'c');
        if ($lock === false || !flock($lock, LOCK_EX)) {
            throw new \RuntimeException('Cannot lock the state');
        }
        try {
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
        } finally {
            fclose($lock);
        }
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
        $names = is_dir($path) ? scandir($path) : [];
        if ($names === false) {
            throw new \RuntimeException('Cannot list the state');
        }
        $ages = [];
        foreach (preg_grep($pattern, $names) as $name) {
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
    private function write(string $path, array $content): void
    {
        AtomicFile::write($path, json_encode($content, JSON_THROW_ON_ERROR | JSON_UNESCAPED_SLASHES), 0600, 0700);
    }
}
