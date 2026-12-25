<?php

// Stores the lists of the checker and deletes what it has finished (README.md).

declare(strict_types=1);

// other sites may share the web space: from here on this request can open no file of theirs
ini_set('open_basedir', dirname(__DIR__));

use Micropolis\Score\Change;
use Micropolis\Score\Endpoint;
use Micropolis\Score\Lists;
use Micropolis\Score\RateLimit;
use Micropolis\Score\Settings;
use Micropolis\Score\SignedRequest;
use Micropolis\Score\State;

require __DIR__ . '/../src/AtomicFile.php';
require __DIR__ . '/../src/Change.php';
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

Endpoint::answer(static function (): void {
    $folder = dirname(__DIR__);
    $settings = Settings::load();
    $state = new State("$folder/state", $settings);
    $limit = new RateLimit("$folder/state", $settings);
    $body = SignedRequest::read($folder, $state, $limit, 'POST', 'store.php', Change::MAX_BODY);
    Change::from($body)->applyTo(new Lists(__DIR__ . '/lists'), $state);
});
