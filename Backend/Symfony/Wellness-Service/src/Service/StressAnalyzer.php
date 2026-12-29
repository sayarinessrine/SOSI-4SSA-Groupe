<?php

namespace App\Service;

use App\Entity\StressType;
use App\Entity\UserWellbeingData;

final class StressAnalyzer
{
    public const MODEL_VERSION = 'regles-v1';
    private const SYMPTOMS = ['anxietyTension', 'sleepProblems', 'restlessness', 'headaches', 'irritability', 'concentrationProblems', 'sadnessLowMood', 'healthIssues', 'lonelinessIsolation', 'weightChanges'];
    private const PRESSURES = ['academicOverload', 'peerCompetition', 'relationshipStress', 'workEnvironment', 'lackRelaxationTime', 'homeEnvironment'];

    public function analyze(UserWellbeingData $data): array
    {
        $symptoms = $this->average($data, self::SYMPTOMS);
        $pressures = $this->average($data, self::PRESSURES);
        $global = 0.5 * $symptoms + 0.3 * $pressures + 0.2 * $data->getAnswer('stressExperience');
        $score = round(($global - 1) / 4 * 100, 2);

        if ($score < 35) {
            $type = StressType::NO_STRESS;
            $margin = (35 - $score) / 35;
        } elseif ($symptoms >= 3) {
            $type = StressType::DISTRESS;
            $margin = min(($score - 35) / 30, ($symptoms - 3) / 1.5);
        } else {
            $type = StressType::EUSTRESS;
            $margin = min(($score - 35) / 30, (3 - $symptoms) / 1.5);
        }

        return [
            'type' => $type,
            'score' => $score,
            'confidence' => round(0.55 + 0.40 * min(1, max(0, $margin)), 2),
            'recommendations' => $this->recommendations($data, $type),
        ];
    }

    private function average(UserWellbeingData $data, array $fields): float
    {
        return array_sum(array_map($data->getAnswer(...), $fields)) / count($fields);
    }

    private function recommendations(UserWellbeingData $d, StressType $type): array
    {
        $r = [];
        if ($type === StressType::DISTRESS && $d->getAnswer('sadnessLowMood') >= 4) $r[] = 'Important : parlez de ce que vous ressentez à un professionnel de santé.';
        if ($d->getAnswer('sleepProblems') >= 4) $r[] = 'Sommeil : couchez-vous à heure fixe et évitez les écrans avant de dormir.';
        if ($d->getAnswer('anxietyTension') >= 4 || $d->getAnswer('restlessness') >= 4) $r[] = 'Respiration : pratiquez 5 minutes de respiration lente, plusieurs fois par jour.';
        if ($d->getAnswer('academicOverload') >= 4 || $d->getAnswer('workEnvironment') >= 4) $r[] = 'Organisation : découpez le travail en petites tâches et prévoyez des pauses.';
        if ($d->getAnswer('lackRelaxationTime') >= 4) $r[] = 'Détente : gardez 30 minutes par jour pour une activité qui vous fait du bien.';
        if ($d->getAnswer('lonelinessIsolation') >= 4) $r[] = 'Lien social : échangez avec une personne de confiance ou un groupe de soutien.';
        if ($d->getAnswer('weightChanges') >= 4 || $d->getAnswer('healthIssues') >= 4) $r[] = 'Santé : parlez de ces changements à un professionnel de santé.';
        if ($d->getAnswer('headaches') >= 4) $r[] = 'Maux de tête : faites des pauses écran régulières et hydratez-vous.';
        if ($d->getAnswer('classAttendance') <= 2) $r[] = 'Rythme : reprendre une présence régulière en cours peut aider à réduire la pression.';
        $r[] = 'Activité physique : essayez une marche ou une activité adaptée chaque jour.';
        if ($type === StressType::NO_STRESS && count($r) === 1) $r[] = 'Continuez vos bonnes habitudes et refaites le questionnaire régulièrement.';
        return array_slice($r, 0, 5);
    }
}
