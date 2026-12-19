<?php

declare(strict_types=1);

namespace Micropolis\Report;

/**
 * Files a report as an issue of a private repository. An issue takes no attachments through the API,
 * so the files go into the repository and the issue links them.
 */
final class ReportIssue
{
    // GitHub takes 65,536 characters; the links and the fence need some of them
    private const MAX_TEXT = 60_000;

    public function __construct(private readonly GitHub $github)
    {
    }

    /** Fails unless GitHub accepts the token and the repository is private. */
    public function check(): void
    {
        // a report may hold an address and a picture, which nobody but the maintainer may see
        if (($this->github->request('GET', '')['private'] ?? false) !== true) {
            throw new GitHubFailure('the repository is not private');
        }
    }

    public function file(Report $report): void
    {
        $this->check();
        $folder = 'reports/' . gmdate('Y-m-d') . '-' . bin2hex(random_bytes(8));
        $body = [];
        if ($report->reply !== '') {
            $body[] = self::quoted("Reply to: $report->reply");
        }
        $body[] = self::quoted(substr($report->text, 0, self::MAX_TEXT));
        if (strlen($report->text) > self::MAX_TEXT) {
            $body[] = '[report.txt](' . $this->store($folder, 'report.txt', $report->text) . ')';
        }
        if ($report->city !== '') {
            $body[] = '[city.cty](' . $this->store($folder, 'city.cty', $report->city) . ')';
        }
        if ($report->picture !== '') {
            $address = $this->store($folder, 'screenshot.png', $report->picture);
            $body[] = "![screenshot.png]($address?raw=true)";
        }
        $this->github->request('POST', '/issues', [
            'title' => $report->title === '' ? 'Problem report' : $report->title,
            'body' => implode("\n\n", $body),
        ]);
    }

    /** Stores a file and returns the address of its page. */
    private function store(string $folder, string $name, string $content): string
    {
        $answer = $this->github->request('PUT', "/contents/$folder/$name", [
            'message' => "Add $name of a report",
            'content' => base64_encode($content),
        ]);

        return $answer['content']['html_url'];
    }

    /** A code block, so that nothing a stranger wrote becomes a link, a picture or a mention. */
    private static function quoted(string $text): string
    {
        preg_match_all('/`+/', $text, $runs);
        $fence = str_repeat('`', max(3, 1 + max([0, ...array_map(strlen(...), $runs[0])])));

        return "{$fence}text\n$text\n$fence";
    }
}
