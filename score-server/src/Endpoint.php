<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** Answers a request with a status only: nothing is shown, and no text of the request is logged. */
final class Endpoint
{
    /** @param \Closure(): void $task throws a Refusal for what it does not take */
    public static function answer(\Closure $task): void
    {
        ini_set('display_errors', '0');
        header_remove('X-Powered-By');
        try {
            $task();
            http_response_code(204);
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
