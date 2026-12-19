<?php

// Takes the problem reports that players send from the game (ReportPost of the client) and files
// them as issues of the private repository in config.php. It answers with a status only and shows nothing.

declare(strict_types=1);

use Micropolis\Report\GitHub;
use Micropolis\Report\GitHubFailure;
use Micropolis\Report\LostReports;
use Micropolis\Report\RateLimit;
use Micropolis\Report\Refusal;
use Micropolis\Report\Report;
use Micropolis\Report\ReportIssue;

foreach (['GitHub', 'GitHubFailure', 'LostReports', 'RateLimit', 'Refusal', 'Report', 'ReportIssue'] as $type) {
    require __DIR__ . "/../src/$type.php";
}

try {
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        header('Allow: POST');
        throw new Refusal(405, 'only POST');
    }
    // a header of its own, which a browser sends for a web page only if this server allowed it
    if (($_SERVER['HTTP_X_MICROPOLIS_REPORT'] ?? '') !== '1') {
        throw new Refusal(403, 'not the game');
    }
    // PHP drops all fields of a request above post_max_size, which then looks empty
    if ((int) ($_SERVER['CONTENT_LENGTH'] ?? 0) > ini_parse_quantity((string) ini_get('post_max_size'))) {
        throw new Refusal(413, 'too large');
    }
    $config = require getenv('MICROPOLIS_REPORT_CONFIG') ?: __DIR__ . '/../config.php';
    // other sites may share the web space, so this request can open no file of theirs from here on
    ini_set('open_basedir', dirname(__DIR__) . PATH_SEPARATOR . $config['state']);

    $isCheck = isset($_POST['check']);
    $report = $isCheck ? null : Report::from($_POST);
    (new RateLimit($config['state'], $config['perSender'], $config['perDay']))
        ->count($_SERVER['REMOTE_ADDR'], time());
    $github = new GitHub($config['api'] ?? 'https://api.github.com', $config['repository'], $config['token']);
    $issues = new ReportIssue($github);
    $lost = new LostReports($config['state']);
    if ($isCheck) {
        $issues->check();
        if ($lost->anySince(time() - 86_400)) {
            throw new GitHubFailure('a report was lost within a day');
        }
    } else {
        try {
            $issues->file($report);
        } catch (\Throwable $failure) {
            $lost->remember();
            throw $failure;
        }
    }
    http_response_code(204);
} catch (Refusal $refusal) {
    http_response_code($refusal->getCode());
} catch (GitHubFailure $failure) {
    error_log('Cannot file a report: ' . $failure->getMessage());
    http_response_code(502);
} catch (\Throwable $failure) {
    error_log('Cannot take a report: ' . $failure->getMessage());
    http_response_code(500);
}
