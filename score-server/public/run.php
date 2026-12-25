<?php

// Gives the checker one run that waits, as it is kept: run.php?id=<id> (README.md).

declare(strict_types=1);

// other sites may share the web space: from here on this request can open no file of theirs
ini_set('open_basedir', dirname(__DIR__));

use Micropolis\Score\Endpoint;
use Micropolis\Score\Fields;
use Micropolis\Score\RateLimit;
use Micropolis\Score\Refusal;
use Micropolis\Score\Settings;
use Micropolis\Score\SignedRequest;
use Micropolis\Score\State;

require __DIR__ . '/../src/AtomicFile.php';
require __DIR__ . '/../src/Endpoint.php';
require __DIR__ . '/../src/Fields.php';
require __DIR__ . '/../src/Lock.php';
require __DIR__ . '/../src/RateLimit.php';
require __DIR__ . '/../src/Refusal.php';
require __DIR__ . '/../src/Sender.php';
require __DIR__ . '/../src/Settings.php';
require __DIR__ . '/../src/SignedRequest.php';
require __DIR__ . '/../src/State.php';

Endpoint::answer(static function (): string {
    $folder = dirname(__DIR__);
    $settings = Settings::load();
    $state = new State("$folder/state", $settings);
    SignedRequest::read($folder, $state, new RateLimit("$folder/state", $settings), 'GET', 'run.php', 0);
    if (preg_match('~\Aid=(' . Fields::ID . ')\z~', $_SERVER['QUERY_STRING'] ?? '', $query) !== 1) {
        throw new Refusal(400);
    }

    return $state->waitingRun($query[1]) ?? throw new Refusal(404);
});
