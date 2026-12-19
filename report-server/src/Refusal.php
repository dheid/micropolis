<?php

declare(strict_types=1);

namespace Micropolis\Report;

/** A report that is not taken; the code is the HTTP status of the answer. */
final class Refusal extends \RuntimeException
{
    public function __construct(int $status, string $reason)
    {
        parent::__construct($reason, $status);
    }
}
