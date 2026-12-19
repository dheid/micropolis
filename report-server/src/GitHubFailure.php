<?php

declare(strict_types=1);

namespace Micropolis\Report;

/** GitHub did not take a report; the message goes to the log of the server only. */
final class GitHubFailure extends \RuntimeException
{
}
