<?php

// Takes the request of a player to remove a published run. The answer is the same whether the id
// exists and the key fits or not (README.md).

declare(strict_types=1);

// other sites may share the web space: from here on this request can open no file of theirs
ini_set('open_basedir', dirname(__DIR__));

use Micropolis\Score\Endpoint;
use Micropolis\Score\Form;
use Micropolis\Score\RateLimit;
use Micropolis\Score\Removal;
use Micropolis\Score\Sender;
use Micropolis\Score\Settings;
use Micropolis\Score\State;

require __DIR__ . '/../src/AtomicFile.php';
require __DIR__ . '/../src/Endpoint.php';
require __DIR__ . '/../src/Fields.php';
require __DIR__ . '/../src/Form.php';
require __DIR__ . '/../src/Lock.php';
require __DIR__ . '/../src/RateLimit.php';
require __DIR__ . '/../src/Refusal.php';
require __DIR__ . '/../src/Removal.php';
require __DIR__ . '/../src/Sender.php';
require __DIR__ . '/../src/Settings.php';
require __DIR__ . '/../src/State.php';

Endpoint::answer(static function (): void {
    $folder = dirname(__DIR__) . '/state';
    $settings = Settings::load();
    $state = new State($folder, $settings);
    // the cheapest reasons to refuse come first, and none of them reads the body
    $state->refuseWhenClosed();
    Form::check(Removal::MAX_BODY);
    $asked = (new RateLimit($folder, $settings))->countOther(Sender::network(), time());
    Removal::from(Form::read(Removal::MAX_BODY, Removal::FIELD_COUNT))->applyTo($state, $asked);
});
