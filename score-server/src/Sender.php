<?php

declare(strict_types=1);

namespace Micropolis\Score;

/** Who sends a request, as far as the limits tell senders apart. */
final class Sender
{
    private const IPV4_AS_IPV6 = "\0\0\0\0\0\0\0\0\0\0\xff\xff";

    /**
     * The address of the connection, never one from a header, which a client writes itself. One household
     * has a whole /64 network of IPv6 addresses, so that is one sender.
     */
    public static function network(): string
    {
        $address = (string) ($_SERVER['REMOTE_ADDR'] ?? '');
        $bytes = @inet_pton($address);
        if ($bytes === false) {
            return $address;
        }
        if (strlen($bytes) === 16) {
            return str_starts_with($bytes, self::IPV4_AS_IPV6) ? substr($bytes, 12) : substr($bytes, 0, 8);
        }

        return $bytes;
    }
}
