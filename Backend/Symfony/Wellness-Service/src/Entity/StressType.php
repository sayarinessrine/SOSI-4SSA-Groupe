<?php

namespace App\Entity;

enum StressType: string
{
    case NO_STRESS = 'NO_STRESS';
    case EUSTRESS = 'EUSTRESS';
    case DISTRESS = 'DISTRESS';

    public function label(): string
    {
        return match ($this) {
            self::NO_STRESS => 'Pas de stress significatif',
            self::EUSTRESS => 'Stress positif (motivant)',
            self::DISTRESS => 'Stress négatif (détresse)',
        };
    }
}
