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
        if (!@unlink($this->pending($id)) && is_file($this->pending($id))) {
            throw new \RuntimeException('Cannot delete a file of the state');
        }
    }

    /**
     * Keeps a request for removal. Its name holds the secret's hash, so that no request can replace
     * one with another key: ids are public, and anybody can ask to remove any of them.
     */
    public function keepRemoval(string $id, #[\SensitiveParameter] string $secret): void
    {
        $name = $id . '.' . hash('sha256', $secret);
        $this->write("$this->folder/deletions/$name.json", ['id' => $id, 'secret' => $secret]);
    }

    /** @param array<string, int|string> $content */
    private function write(string $path, array $content): void
    {
        umask(0077);
        $folder = dirname($path);
        // another request may have made the folder in between, which the second is_dir() sees
        if (!is_dir($folder) && !@mkdir($folder, 0700, true) && !is_dir($folder)) {
            throw new \RuntimeException('Cannot make a folder of the state');
        }
        $json = json_encode($content, JSON_THROW_ON_ERROR | JSON_UNESCAPED_SLASHES);
        // a name that no reader of *.json takes for a finished file
        $temporary = $folder . '/.new-' . bin2hex(random_bytes(16));
        if (@file_put_contents($temporary, $json) !== strlen($json) || !@rename($temporary, $path)) {
            @unlink($temporary);
            throw new \RuntimeException('Cannot write a file of the state');
        }
    }
}
