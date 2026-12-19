<?php

// Takes the problem reports that players send from the game (ReportPost of the client) and mails
// them to the address in config.php. It answers with a status only and shows nothing.

declare(strict_types=1);

use Micropolis\Report\RateLimit;
use Micropolis\Report\Refusal;
use Micropolis\Report\Report;
use Micropolis\Report\ReportMail;
use PHPMailer\PHPMailer\Exception as MailFailure;

require __DIR__ . '/../vendor/autoload.php';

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

    $report = Report::from($_POST);
    (new RateLimit($config['state'], $config['perSender'], $config['perDay']))
        ->count($_SERVER['REMOTE_ADDR'], time());
    (new ReportMail($config['from'], $config['to']))->send($report);
    http_response_code(204);
} catch (Refusal $refusal) {
    http_response_code($refusal->getCode());
} catch (MailFailure $failure) {
    error_log('Cannot mail a report: ' . $failure->getMessage());
    http_response_code(502);
} catch (\Throwable $failure) {
    error_log('Cannot take a report: ' . $failure->getMessage());
    http_response_code(500);
}
