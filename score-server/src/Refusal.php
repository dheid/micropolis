<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** A request that is not taken; the code is the HTTP status of the answer. */
final class Refusal extends \RuntimeException
{
    public function __construct(int $status)
    {
        parent::__construct('refused', $status);
    }
}
