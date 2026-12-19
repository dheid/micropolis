<?php

// Copy to config.php, which Git ignores, and fill in the addresses.
return [
    // who receives the reports
    'to' => 'reports@example.org',
    // an address of the web space's own domain, or mail servers refuse the mail as forged
    'from' => 'micropolis-report@example.org',
    // a folder the script may write to, outside of public/
    'state' => __DIR__ . '/state',
    // accepted reports of one sender per hour and of all senders per day
    'perSender' => 5,
    'perDay' => 100,
];
