<?php

// Stands in for the GitHub API in test.sh: stores what the script sends in the folder STORE and
// answers as the repository of the file "mode" there would: private, public or broken.

declare(strict_types=1);

$store = getenv('STORE');
$mode = trim((string) file_get_contents("$store/mode"));
$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);
$sent = json_decode((string) file_get_contents('php://input'), true) ?? [];
header('Content-Type: application/json');
if (($_SERVER['HTTP_AUTHORIZATION'] ?? '') !== 'Bearer secret-token') {
    http_response_code(401);
    echo '{}';
} elseif ($path === '/repos/me/reports') {
    echo json_encode(['private' => $mode !== 'public']);
} elseif ($mode === 'broken') {
    http_response_code(500);
    echo '{}';
} elseif ($_SERVER['REQUEST_METHOD'] === 'PUT') {
    $name = basename($path);
    file_put_contents("$store/$name", base64_decode($sent['content'], true));
    http_response_code(201);
    echo json_encode(['content' => ['html_url' => "https://github.example/$name"]]);
} else {
    file_put_contents("$store/issue", $sent['title'] . "\n" . $sent['body']);
    http_response_code(201);
    echo '{}';
}
