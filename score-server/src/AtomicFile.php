<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** Writes a file under a temporary name and renames it, so that it is there as a whole or not at all. */
final class AtomicFile
{
    /**
     * @param int $mode who may use the file
     * @param int $folderMode who may use the folders that have to be made for it
     */
    public static function write(string $path, string $content, int $mode, int $folderMode): void
    {
        // closed to others until the mode is set
        umask(0077);
        $folder = dirname($path);
        self::makeFolder($folder, $folderMode);
        // a name that no reader of *.json takes for a finished file
        $temporary = $folder . '/.new-' . bin2hex(random_bytes(16));
        if (
            @file_put_contents($temporary, $content) !== strlen($content)
            || !@chmod($temporary, $mode)
            || !@rename($temporary, $path)
        ) {
            @unlink($temporary);
            throw new \RuntimeException('Cannot write a file');
        }
    }

    public static function makeFolder(string $folder, int $mode): void
    {
        if (is_dir($folder)) {
            return;
        }
        self::makeFolder(dirname($folder), $mode);
        if (@mkdir($folder, $mode)) {
            chmod($folder, $mode);
        } elseif (!is_dir($folder)) {
            // another request may have made it in between, which is_dir() sees
            throw new \RuntimeException('Cannot make a folder');
        }
    }

    /** Deletes the temporary files of a folder that were written before a time. */
    public static function removeLeftovers(string $folder, int $before): void
    {
        foreach (is_dir($folder) ? preg_grep('~\A\.new-[0-9a-f]{32}\z~', scandir($folder) ?: []) : [] as $name) {
            $written = @filemtime("$folder/$name");
            if ($written !== false && $written < $before) {
                self::delete("$folder/$name");
            }
        }
    }

    /** Deletes a file; one that is not there is no failure. */
    public static function delete(string $path): void
    {
        if (!@unlink($path) && file_exists($path)) {
            throw new \RuntimeException('Cannot delete a file');
        }
    }
}
