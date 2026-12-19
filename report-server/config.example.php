<?php

// Copy to config.php, which Git ignores, and fill in the repository and the token.
return [
    // the repository that gets the issues; it must be private, or the script files nothing
    'repository' => 'owner/reports',
    // a fine-grained token for this repository alone: Contents and Issues, read and write
    'token' => 'github_pat_…',
    // a folder the script may write to, outside of public/; one outside of the script's own folder must exist
    'state' => __DIR__ . '/state',
    // accepted reports of one sender per hour and of all senders per day
    'perSender' => 5,
    'perDay' => 100,
];
