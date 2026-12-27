<?php

namespace App\Entity;

use Doctrine\ORM\Mapping as ORM;

#[ORM\Entity]
#[ORM\Table(name: 'stress_prediction')]
#[ORM\Index(name: 'idx_prediction_user', columns: ['user_id'])]
#[ORM\UniqueConstraint(name: 'UKp0ru3gm3e2nqmgtycwpjfsysj', columns: ['wellbeing_data_id'])]
class StressPrediction
{
    #[ORM\Id]
    #[ORM\GeneratedValue]
    #[ORM\Column(type: 'bigint')]
    private ?int $id = null;

    #[ORM\Column(name: 'user_id', length: 255)]
    private string $userId;

    #[ORM\OneToOne(targetEntity: UserWellbeingData::class, cascade: ['remove'])]
    #[ORM\JoinColumn(name: 'wellbeing_data_id', nullable: false)]
    private UserWellbeingData $wellbeingData;

    #[ORM\Column(name: 'predicted_stress_type', enumType: StressType::class, length: 15)]
    private StressType $predictedStressType;

    #[ORM\Column(name: 'predicted_label', length: 60)]
    private string $predictedLabel;

    #[ORM\Column(name: 'confidence_score')]
    private float $confidenceScore;

    #[ORM\Column(name: 'score_stress')]
    private float $scoreStress;

    #[ORM\Column(name: 'model_version', length: 20)]
    private string $modelVersion = 'regles-v1';

    #[ORM\Column(name: 'recommendation', length: 1500, nullable: true)]
    private ?string $recommendation;

    #[ORM\Column(name: 'created_at', type: 'datetime_immutable')]
    private \DateTimeImmutable $createdAt;

    public function __construct(string $userId, UserWellbeingData $wellbeingData, StressType $type, float $confidence, float $score, array $recommendations)
    {
        $this->userId = $userId;
        $this->wellbeingData = $wellbeingData;
        $this->predictedStressType = $type;
        $this->predictedLabel = $type->label();
        $this->confidenceScore = $confidence;
        $this->scoreStress = $score;
        $this->recommendation = $recommendations ? implode("\n", $recommendations) : null;
        $this->createdAt = new \DateTimeImmutable();
    }

    public function getId(): ?int { return $this->id; }
    public function getUserId(): string { return $this->userId; }
    public function getWellbeingData(): UserWellbeingData { return $this->wellbeingData; }
    public function getPredictedStressType(): StressType { return $this->predictedStressType; }
    public function getPredictedLabel(): string { return $this->predictedLabel; }
    public function getConfidenceScore(): float { return $this->confidenceScore; }
    public function getScoreStress(): float { return $this->scoreStress; }
    public function getModelVersion(): string { return $this->modelVersion; }
    public function getRecommendations(): array { return $this->recommendation ? explode("\n", $this->recommendation) : []; }
    public function getCreatedAt(): \DateTimeImmutable { return $this->createdAt; }
}
