<?php
// Creates the database with test teachers (two share an email, one has none).
require __DIR__.'/app/autoload.php';
$db = new wenom\Database(new wenom\Config());
$pdo = new PDO('sqlite:'.__DIR__.'/app/db/app.sqlite');
$ins = $pdo->prepare("INSERT INTO Lehrer(id, ts, daten, eMailDienstlich, passwordHash, art2FA, istErstanmeldung) VALUES (?, 1, ?, ?, ?, ?, 0)");
foreach ([[1, 'lehrer@schule.test', 1], [2, 'doppelt@schule.test', 0], [3, 'DOPPELT@schule.test', 0], [4, null, 0]] as [$id, $mail, $tfa]) {
    $hash = password_hash('kennwort-sehr-lang-123', PASSWORD_DEFAULT);
    $daten = json_encode(['id' => $id, 'eMailDienstlich' => $mail, 'passwordHash' => $hash, 'art2FA' => $tfa, 'totpSecret' => 'JBSWY3DPEHPK3PXP',
        'istErstanmeldung' => false, 'istInitialPassword' => false]);
    $ins->execute([$id, $daten, $mail, $hash, $tfa]);
}
echo "seeded\n";
