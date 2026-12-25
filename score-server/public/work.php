<?php

// Tells the checker what waits: the ids of the runs and the requests for removal (README.md).

declare(strict_types=1);

// other sites may share the web space: from here on this request can open no file of theirs
ini_set('open_basedir', dirname(__DIR__));

use Micropolis\Score\Endpoint;
use Micropolis\Score\Lists;
use Micropolis\Score\RateLimit;
use Micropolis\Score\Refusal;
use Micropolis\Score\Settings;
use Micropolis\Score\SignedRequest;
use Micropolis\Score\State;

require __DIR__ . '/../src/AtomicFile.php';
require __DIR__ . '/../src/Endpoint.php';
require __DIR__ . '/../src/Fields.php';
require __DIR__ . '/../src/Lists.php';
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
    $limit = new RateLimit("$folder/state", $settings);
    SignedRequest::read($folder, $state, $limit, 'GET', 'work.php', 0);
    if (($_SERVER['QUERY_STRING'] ?? '') !== '') {
        throw new Refusal(400);
    }
    // there is no scheduled task: each run of the checker starts here and removes what is too old
    $now = time();
    $state->removeOld($now);
    (new Lists(__DIR__ . '/lists'))->removeLeftovers($now - 3_600);
    // as many as an answer may hold; what is left follows when these are done
    $work = ['runs' => $state->waitingIds(100), 'removals' => $state->removals(1000)];

    return json_encode($work, JSON_THROW_ON_ERROR);
});
