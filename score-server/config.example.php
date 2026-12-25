<?php

// The limits of the score server (README.md), here with the values that hold without a configuration.
// Copy the file to config.php beside public/ and keep only what differs.

return [
    'submissionsPerHour' => 20,
    'requestsPerHour' => 60,
    'submissionsPerDay' => 1_000,
    'waitingRuns' => 500,
    'stateBytes' => 200_000_000,
    'removalRequests' => 2_000,
    'senders' => 10_000,
];
