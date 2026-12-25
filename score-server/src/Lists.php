<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * The lists in public/lists/, which the web server gives out. A path is one that passed Change. No
 * symbolic link is followed, so nothing outside can be written or removed through one.
 */
final class Lists
{
    private const FILE_MODE = 0644;
    private const FOLDER_MODE = 0755;

    public function __construct(private readonly string $folder)
    {
    }

    /**
     * Refuses when something on the way to one of these paths is a symbolic link. is_link() cannot tell:
     * it says no for a link that leads out of open_basedir. So a name that the folder lists must be found
     * at just this place.
     *
     * @param list<string> $paths
     */
    public function refuseLinks(array $paths): void
    {
        $listings = [];
        foreach ($paths as $path) {
            $folder = (string) realpath(dirname($this->folder));
            foreach ([basename($this->folder), ...explode('/', $path)] as $name) {
                $listings[$folder] ??= array_flip(scandir($folder) ?: []);
                // nothing there yet, so nothing below it
                if (!isset($listings[$folder][$name])) {
                    break;
                }
                $next = "$folder/$name";
                if (@realpath($next) !== $next) {
                    throw new \RuntimeException('A symbolic link among the lists');
                }
                $folder = $next;
            }
        }
    }

    /** Removes the temporary files that killed requests left among the lists. */
    public function removeLeftovers(int $before): void
    {
        $folder = realpath($this->folder);
        if ($folder !== false) {
            self::removeLeftoversBelow($folder, $before);
        }
    }

    private static function removeLeftoversBelow(string $folder, int $before): void
    {
        AtomicFile::removeLeftovers($folder, $before);
        foreach (array_diff(scandir($folder) ?: [], ['.', '..']) as $name) {
            $path = "$folder/$name";
            // only a folder that is found at just this place: no symbolic link is followed
            if (@is_dir($path) && @realpath($path) === $path) {
                self::removeLeftoversBelow($path, $before);
            }
        }
    }

    public function store(string $path, string $text): void
    {
        AtomicFile::write("$this->folder/$path", $text, self::FILE_MODE, self::FOLDER_MODE);
    }

    /** Removes a list, and the folders that are empty without it. */
    public function remove(string $path): void
    {
        AtomicFile::delete("$this->folder/$path");
        for ($folder = dirname($path); $folder !== '.'; $folder = dirname($folder)) {
            // fails for a folder that still holds something, which then stays
            if (!@rmdir("$this->folder/$folder")) {
                return;
            }
        }
    }
}
