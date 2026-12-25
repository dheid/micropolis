<?php

// Takes a run that a player publishes and keeps it until the checker fetches it (README.md).

declare(strict_types=1);

// other sites may share the web space: from here on this request can open no file of theirs
ini_set('open_basedir', dirname(__DIR__));

use Micropolis\Score\Endpoint;
use Micropolis\Score\Form;
use Micropolis\Score\RateLimit;
use Micropolis\Score\Sender;
use Micropolis\Score\Settings;
use Micropolis\Score\State;
use Micropolis\Score\Submission;

require __DIR__ . '/../src/AtomicFile.php';
require __DIR__ . '/../src/Endpoint.php';
require __DIR__ . '/../src/Fields.php';
require __DIR__ . '/../src/Form.php';
require __DIR__ . '/../src/Lock.php';
require __DIR__ . '/../src/RateLimit.php';
require __DIR__ . '/../src/Refusal.php';
require __DIR__ . '/../src/Sender.php';
require __DIR__ . '/../src/Settings.php';
require __DIR__ . '/../src/State.php';
require __DIR__ . '/../src/Submission.php';

Endpoint::answer(static function (): void {
    $folder = dirname(__DIR__) . '/state';
    $settings = Settings::load();
    $state = new State($folder, $settings);
    $limit = new RateLimit($folder, $settings);
    $now = time();
    // the cheapest reasons to refuse come first, and none of them reads the body
    $state->refuseWhenClosed();
    Form::check(Submission::MAX_BODY);
    $limit->requireRoomToday($now);
    $limit->countSubmission(Sender::network(), $now);
    $submission = Submission::from(Form::read(Submission::MAX_BODY, Submission::FIELD_COUNT));
    $submission->keepIn($state, $limit, $now);
});
