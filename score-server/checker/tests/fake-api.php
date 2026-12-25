<?php
// Stands for the metadata server and the Cloud Run API in the test of cloud.sh. It keeps the executions in
// the folder $FAKE_API: <job>.json, a list, newest first, and the calls in "calls". The file "replay" says
// what a started replay does: succeed (it writes the verdicts that "verdicts" lists), fail, hang or refuse.
$folder = getenv('FAKE_API');
$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
file_put_contents("$folder/calls", $_SERVER['REQUEST_METHOD'] . " $path\n", FILE_APPEND);
$jobs = '/v2/projects/my-test-project/locations/europe-west1/jobs/';

function answer(int $status, string $body): void {
    http_response_code($status);
    echo $body;
    exit;
}

if (str_starts_with($path, '/computeMetadata/v1/')) {
    if (($_SERVER['HTTP_METADATA_FLAVOR'] ?? '') !== 'Google') {
        answer(403, '');
    }
    match (substr($path, strlen('/computeMetadata/v1/'))) {
        'project/project-id' => answer(200, 'my-test-project'),
        'instance/region' => answer(200, 'projects/424242/regions/europe-west1'),
        'instance/service-accounts/default/token' => answer(200, '{"access_token":"SECRET-ACCESS-TOKEN"}'),
        default => answer(404, ''),
    };
}
if (($_SERVER['HTTP_AUTHORIZATION'] ?? '') !== 'Bearer SECRET-ACCESS-TOKEN') {
    answer(401, '');
}
if (!str_starts_with($path, $jobs)) {
    answer(404, '');
}
$rest = substr($path, strlen($jobs));
$read = fn (string $job): array => is_file("$folder/$job.json")
    ? json_decode(file_get_contents("$folder/$job.json"), true) : [];

if ($_SERVER['REQUEST_METHOD'] === 'GET' && preg_match('#^([a-z]+)/executions$#', $rest, $match)) {
    $job = $match[1];
    $executions = $read($job);
    $mode = is_file("$folder/replay") ? trim(file_get_contents("$folder/replay")) : 'succeed';
    // a started replay ends at the second question after its start
    if ($job === 'replay' && isset($executions[0]['asked']) && !isset($executions[0]['completionTime'])) {
        if (++$executions[0]['asked'] > 2 && $mode !== 'hang') {
            $executions[0]['completionTime'] = '2026-12-25T12:00:00Z';
            if ($mode === 'succeed' && is_file("$folder/verdicts")) {
                foreach (file("$folder/verdicts", FILE_IGNORE_NEW_LINES) as $file) {
                    file_put_contents($file, '{"accepted":true}');
                }
            }
        }
        file_put_contents("$folder/replay.json", json_encode($executions));
    }
    answer(200, json_encode($executions === [] ? new stdClass() : ['executions' => $executions]));
}
if ($_SERVER['REQUEST_METHOD'] === 'POST' && $rest === 'replay:run') {
    if (is_file("$folder/replay") && trim(file_get_contents("$folder/replay")) === 'refuse') {
        answer(403, '{"error":{"code":403}}');
    }
    $name = "projects/my-test-project/locations/europe-west1/jobs/replay/executions/replay-new";
    $executions = $read('replay');
    array_unshift($executions, ['name' => $name, 'createTime' => '2026-12-25T11:00:00Z', 'asked' => 0]);
    file_put_contents("$folder/replay.json", json_encode($executions));
    answer(200, json_encode(['name' => 'operations/1', 'metadata' => ['name' => $name]]));
}
answer(404, '');
