<?php

// Tells the checker what waits: the ids of the runs and the requests for removal (README.md).

declare(strict_types=1);

// other sites may share the web space: from here on this request can open no file of theirs
ini_set('open_basedir', dirname(__DIR__));

use Micropolis\Score\Endpoint;
use Micropolis\Score\Refusal;
use Micropolis\Score\SignedRequest;
use Micropolis\Score\State;

require __DIR__ . '/../src/AtomicFile.php';
require __DIR__ . '/../src/Endpoint.php';
require __DIR__ . '/../src/Fields.php';
require __DIR__ . '/../src/Refusal.php';
require __DIR__ . '/../src/SignedRequest.php';
require __DIR__ . '/../src/State.php';

Endpoint::answer(static function (): string {
    $folder = dirname(__DIR__);
    $state = new State("$folder/state");
    SignedRequest::read($folder, $state, 'GET', 'work.php', 0);
    if (($_SERVER['QUERY_STRING'] ?? '') !== '') {
        throw new Refusal(400);
    }
    // as many as an answer may hold; what is left follows when these are done
    $work = ['runs' => $state->waitingIds(100), 'removals' => $state->removals(1000)];

    return json_encode($work, JSON_THROW_ON_ERROR);
});
