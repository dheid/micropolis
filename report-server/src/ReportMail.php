<?php

declare(strict_types=1);

namespace Micropolis\Report;

use PHPMailer\PHPMailer\PHPMailer;

/** Sends a report on by e-mail, with its files attached; answers go to the player, if they want one. */
final class ReportMail
{
    public function __construct(private readonly string $from, private readonly string $to)
    {
    }

    public function send(Report $report): void
    {
        $mail = new PHPMailer(true);
        $mail->CharSet = PHPMailer::CHARSET_UTF8;
        $mail->setFrom($this->from, 'Micropolis');
        $mail->addAddress($this->to);
        if ($report->reply !== '') {
            $mail->addReplyTo($report->reply);
        }
        $mail->Subject = 'Micropolis report: ' . ($report->title === '' ? 'no title' : $report->title);
        // plain text, so that nothing a stranger wrote is drawn as HTML
        $mail->isHTML(false);
        $mail->Body = $report->text;
        if ($report->picture !== '') {
            $mail->addStringAttachment($report->picture, 'screenshot.png', PHPMailer::ENCODING_BASE64, 'image/png');
        }
        if ($report->city !== '') {
            $mail->addStringAttachment($report->city, 'city.cty');
        }
        $mail->send();
    }
}
