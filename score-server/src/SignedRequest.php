<?php

declare(strict_types=1);

namespace Micropolis\Score;

/**
 * A request of the checker (README.md). The server holds no secret: it knows only the public keys, and
 * takes what one of them signed, which has a time near its own and later than that of the last request.
 */
final class SignedRequest
{
    // the key of the checker and the spare one, beside public/; a missing file signs nothing
    private const KEYS = ['scores-public.pem', 'scores-public-spare.pem'];
    private const FIRST_LINE = 'micropolis-scores-request';
    private const MAX_OFF_MILLIS = 300_000;

    /**
     * Refuses everything but a right request, the cheapest reasons first, so that a stranger costs little.
     * A right one is never refused for the number of requests: only those that fail count, and the body
     * of a change is not read for an address that failed too often and never signed one.
     *
     * @param string $folder the folder of the server
     * @param string $script the name of the script that runs, as the checker signs it
     * @param int $maxBytes the largest body
     * @return string the body
     */
    public static function read(
        string $folder,
        State $state,
        RateLimit $limit,
        string $method,
        string $script,
        int $maxBytes,
    ): string {
        if (($_SERVER['REQUEST_METHOD'] ?? '') !== $method) {
            header("Allow: $method");
            throw new Refusal(405);
        }
        $sender = Sender::network();
        $now = time();
        $time = $_SERVER['HTTP_X_SCORES_TIME'] ?? '';
        $signature = $_SERVER['HTTP_X_SCORES_SIGNATURE'] ?? '';
        // milliseconds since 1970, and a signature of P-256 in Base64, which has about 96 characters
        if (
            preg_match('~\A[1-9][0-9]{12}\z~', $time) !== 1
            || preg_match('~\A[A-Za-z0-9+/]{1,128}={0,2}\z~', $signature) !== 1
            || abs((int) floor(microtime(true) * 1000) - (int) $time) > self::MAX_OFF_MILLIS
        ) {
            throw self::unsigned($limit, $sender, $now);
        }
        if ((int) ($_SERVER['CONTENT_LENGTH'] ?? 0) > $maxBytes) {
            throw new Refusal(413);
        }
        // without a body there is nothing to spare: the signature is checked first
        if ($maxBytes > 0 && $limit->blocksUnverified($sender, $now)) {
            throw new Refusal(429);
        }
        // one byte more than allowed tells a body that is too large, also one without a length
        $body = (string) file_get_contents('php://input', length: $maxBytes + 1);
        if (strlen($body) > $maxBytes) {
            throw new Refusal(413);
        }
        // the query as it was sent, with its question mark
        $query = strstr($_SERVER['REQUEST_URI'] ?? '', '?') ?: '';
        $signed = implode("\n", [self::FIRST_LINE, $method, $script . $query, $time, hash('sha256', $body)]) . "\n";
        if (!self::isSigned($folder, $signed, (string) base64_decode($signature, true))) {
            throw self::unsigned($limit, $sender, $now);
        }
        // only now, so that no stranger can hold the lock or move the time
        if (!$state->accept((int) $time)) {
            throw self::unsigned($limit, $sender, $now);
        }
        $limit->trust($sender, $now);

        return $body;
    }

    private static function isSigned(string $folder, string $signed, string $signature): bool
    {
        foreach (self::KEYS as $file) {
            $pem = @file_get_contents("$folder/$file");
            $key = $pem === false ? false : openssl_pkey_get_public($pem);
            // exactly 1: 0 is a wrong signature, -1 and false are failures
            if ($key !== false && openssl_verify($signed, $signature, $key, OPENSSL_ALGO_SHA256) === 1) {
                return true;
            }
        }

        return false;
    }

    /** The one place of a request that nobody signed: it counts for its sender. */
    private static function unsigned(RateLimit $limit, string $sender, int $now): Refusal
    {
        try {
            $limit->countOther($sender, $now);
        } catch (Refusal) {
            // also when there is no room to remember the sender
            return new Refusal(429);
        }

        return new Refusal(403);
    }
}
