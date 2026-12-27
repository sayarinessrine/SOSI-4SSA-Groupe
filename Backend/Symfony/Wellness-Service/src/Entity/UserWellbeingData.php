<?php

namespace App\Entity;

use Doctrine\ORM\Mapping as ORM;

#[ORM\Entity]
#[ORM\Table(name: 'user_wellbeing_data')]
#[ORM\Index(name: 'idx_wellbeing_user', columns: ['user_id'])]
class UserWellbeingData
{
    public const FIELDS = ['stressExperience', 'anxietyTension', 'sleepProblems', 'restlessness', 'headaches', 'irritability', 'concentrationProblems', 'sadnessLowMood', 'healthIssues', 'lonelinessIsolation', 'academicOverload', 'peerCompetition', 'relationshipStress', 'workEnvironment', 'lackRelaxationTime', 'homeEnvironment', 'classAttendance', 'weightChanges'];

    #[ORM\Id]
    #[ORM\GeneratedValue]
    #[ORM\Column(type: 'bigint')]
    private ?int $id = null;

    #[ORM\Column(name: 'user_id', length: 255)]
    private string $userId;

    #[ORM\Column(length: 10, nullable: true)]
    private ?string $gender;

    #[ORM\Column(nullable: true)]
    private ?int $age;

    #[ORM\Column(name: 'stress_experience')]
    private int $stressExperience;

    #[ORM\Column(name: 'anxiety_tension')]
    private int $anxietyTension;

    #[ORM\Column(name: 'sleep_problems')]
    private int $sleepProblems;

    #[ORM\Column(name: 'restlessness')]
    private int $restlessness;

    #[ORM\Column(name: 'headaches')]
    private int $headaches;

    #[ORM\Column(name: 'irritability')]
    private int $irritability;

    #[ORM\Column(name: 'concentration_problems')]
    private int $concentrationProblems;

    #[ORM\Column(name: 'sadness_low_mood')]
    private int $sadnessLowMood;

    #[ORM\Column(name: 'health_issues')]
    private int $healthIssues;

    #[ORM\Column(name: 'loneliness_isolation')]
    private int $lonelinessIsolation;

    #[ORM\Column(name: 'academic_overload')]
    private int $academicOverload;

    #[ORM\Column(name: 'peer_competition')]
    private int $peerCompetition;

    #[ORM\Column(name: 'relationship_stress')]
    private int $relationshipStress;

    #[ORM\Column(name: 'work_environment')]
    private int $workEnvironment;

    #[ORM\Column(name: 'lack_relaxation_time')]
    private int $lackRelaxationTime;

    #[ORM\Column(name: 'home_environment')]
    private int $homeEnvironment;

    #[ORM\Column(name: 'class_attendance')]
    private int $classAttendance;

    #[ORM\Column(name: 'weight_changes')]
    private int $weightChanges;

    #[ORM\Column(name: 'created_at', type: 'datetime_immutable')]
    private \DateTimeImmutable $createdAt;

    public function __construct(string $userId, ?string $gender, ?int $age, array $answers)
    {
        $this->userId = $userId;
        $this->gender = $gender;
        $this->age = $age;
        foreach (self::FIELDS as $field) {
            $this->$field = (int) $answers[$field];
        }
        $this->createdAt = new \DateTimeImmutable();
    }

    public function getId(): ?int { return $this->id; }
    public function getUserId(): string { return $this->userId; }
    public function getGender(): ?string { return $this->gender; }
    public function getAge(): ?int { return $this->age; }
    public function getCreatedAt(): \DateTimeImmutable { return $this->createdAt; }

    public function getAnswer(string $field): int
    {
        if (!in_array($field, self::FIELDS, true)) {
            throw new \InvalidArgumentException('Indicateur inconnu.');
        }
        return $this->$field;
    }

    public function getIndicators(): array
    {
        return [
            'stressExperience' => $this->stressExperience,
            'anxietyTension' => $this->anxietyTension,
            'sleepProblems' => $this->sleepProblems,
            'restlessness' => $this->restlessness,
            'headaches' => $this->headaches,
            'irritability' => $this->irritability,
            'concentrationProblems' => $this->concentrationProblems,
            'sadnessLowMood' => $this->sadnessLowMood,
            'healthIssues' => $this->healthIssues,
            'lonelinessIsolation' => $this->lonelinessIsolation,
            'academicOverload' => $this->academicOverload,
            'peerCompetition' => $this->peerCompetition,
            'relationshipStress' => $this->relationshipStress,
            'workEnvironment' => $this->workEnvironment,
            'lackRelaxationTime' => $this->lackRelaxationTime,
            'homeEnvironment' => $this->homeEnvironment,
            'classAttendance' => $this->classAttendance,
            'weightChanges' => $this->weightChanges,
        ];
    }
}
