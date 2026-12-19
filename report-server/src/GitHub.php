<?php

declare(strict_types=1);

namespace Micropolis\Report;

/** Sends requests about one repository to the REST API of GitHub. */
final class GitHub
{
    private const TIMEOUT_SECONDS = 8;

    public function __construct(
        private readonly string $api,
        private readonly string $repository,
        #[\SensitiveParameter] private readonly string $token,
    ) {
    }

    /**
     * @param string $path below the repository
     * @param array<string, string>|null $data sent as JSON, nothing if null
     * @return array<mixed> the answer
     */
    public function request(string $method, string $path, ?array $data = null): array
    {
        $headers = [
            'Accept: application/vnd.github+json',
            'Authorization: Bearer ' . $this->token,
            'Content-Type: application/json',
            'User-Agent: micropolis-report-server',
            'X-GitHub-Api-Version: 2022-11-28',
        ];
        $context = stream_context_create(['http' => [
            'method' => $method,
            'header' => $headers,
            'content' => $data === null
                ? ''
                : json_encode($data, JSON_THROW_ON_ERROR | JSON_INVALID_UTF8_SUBSTITUTE),
            'timeout' => self::TIMEOUT_SECONDS,
            // a redirect would take the token along
            'follow_location' => 0,
            'ignore_errors' => true,
        ]]);
        $answer = @fopen("$this->api/repos/$this->repository$path", 'r', false, $context);
        if ($answer === false) {
            throw new GitHubFailure("$method $path: no connection");
        }
        $status = explode(' ', (string) stream_get_meta_data($answer)['wrapper_data'][0])[1] ?? '';
        $body = (string) stream_get_contents($answer);
        fclose($answer);
        if (!str_starts_with($status, '2')) {
            throw new GitHubFailure("$method $path: status $status");
        }

        return json_decode($body, true, flags: JSON_THROW_ON_ERROR);
    }
}
