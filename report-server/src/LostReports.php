<?php

declare(strict_types=1);

namespace Micropolis\Report;

/** Remembers when a report could last not be filed, so that a check tells it; nothing of the report is kept. */
final class LostReports
{
    private readonly string $file;

    public function __construct(string $folder)
    {
        $this->file = "$folder/lost";
    }

    public function remember(): void
    {
        touch($this->file);
    }

    public function anySince(int $time): bool
    {
        return is_file($this->file) && filemtime($this->file) > $time;
    }
}
