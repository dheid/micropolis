<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** Answers a request with a status, or with the JSON of its task; no text of a request is logged. */
final class Endpoint
{
    /**
     * @param \Closure(): (string|null|void) $task returns the JSON to answer with, if it has one, and throws
     *     a Refusal for what it does not take
     */
    public static function answer(\Closure $task): void
    {
        ini_set('display_errors', '0');
        header_remove('X-Powered-By');
        // counts computing alone on Linux, not waiting: the locks give up on their own
        set_time_limit(10);
        try {
            $json = $task();
            if ($json === null) {
                http_response_code(204);
            } else {
                header('Content-Type: application/json');
                header('Cache-Control: no-store');
                header('X-Content-Type-Options: nosniff');
                echo $json;
            }
        } catch (Refusal $refusal) {
            http_response_code($refusal->getCode());
        } catch (\Throwable $failure) {
            // not the message, which could repeat something of the request
            error_log(sprintf(
                'Score server: %s at %s:%d',
                $failure::class,
                basename($failure->getFile()),
                $failure->getLine(),
            ));
            http_response_code(503);
        }
    }
}
