<?php

declare(strict_types=1);

namespace DoctrineMigrations;

use Doctrine\DBAL\Schema\Schema;
use Doctrine\Migrations\AbstractMigration;

final class Version20261227153000 extends AbstractMigration
{
    public function getDescription(): string
    {
        return 'Create or align wellbeing questionnaire and prediction tables';
    }

    public function up(Schema $schema): void
    {
        // The Spring Boot version may already have created these tables. IF NOT EXISTS preserves its records.
        $this->addSql("CREATE TABLE IF NOT EXISTS user_wellbeing_data (id BIGINT AUTO_INCREMENT NOT NULL, user_id VARCHAR(255) NOT NULL, gender VARCHAR(10) DEFAULT NULL, age INT DEFAULT NULL, stress_experience INT NOT NULL, anxiety_tension INT NOT NULL, sleep_problems INT NOT NULL, restlessness INT NOT NULL, headaches INT NOT NULL, irritability INT NOT NULL, concentration_problems INT NOT NULL, sadness_low_mood INT NOT NULL, health_issues INT NOT NULL, loneliness_isolation INT NOT NULL, academic_overload INT NOT NULL, peer_competition INT NOT NULL, relationship_stress INT NOT NULL, work_environment INT NOT NULL, lack_relaxation_time INT NOT NULL, home_environment INT NOT NULL, class_attendance INT NOT NULL, weight_changes INT NOT NULL, created_at DATETIME(6) NOT NULL, INDEX idx_wellbeing_user (user_id), PRIMARY KEY(id)) DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_general_ci` ENGINE = InnoDB");
        $this->addSql("CREATE TABLE IF NOT EXISTS stress_prediction (id BIGINT AUTO_INCREMENT NOT NULL, wellbeing_data_id BIGINT NOT NULL, user_id VARCHAR(255) NOT NULL, predicted_stress_type VARCHAR(15) NOT NULL, predicted_label VARCHAR(60) NOT NULL, confidence_score DOUBLE NOT NULL, score_stress DOUBLE NOT NULL, model_version VARCHAR(20) NOT NULL, recommendation VARCHAR(1500) DEFAULT NULL, created_at DATETIME(6) NOT NULL, UNIQUE INDEX UKp0ru3gm3e2nqmgtycwpjfsysj (wellbeing_data_id), INDEX idx_prediction_user (user_id), PRIMARY KEY(id), CONSTRAINT FKas6wdgjoe7w7pkswh0wtpdxq8 FOREIGN KEY (wellbeing_data_id) REFERENCES user_wellbeing_data (id)) DEFAULT CHARACTER SET utf8mb4 COLLATE `utf8mb4_general_ci` ENGINE = InnoDB");

        // MariaDB ENUM values are retained while Doctrine uses portable VARCHAR mappings.
        $this->addSql('ALTER TABLE user_wellbeing_data MODIFY gender VARCHAR(10) DEFAULT NULL');
        $this->addSql('ALTER TABLE stress_prediction MODIFY predicted_stress_type VARCHAR(15) NOT NULL');
    }

    public function down(Schema $schema): void
    {
        // Keep tables and records: this migration may adopt tables from the Spring backend.
        $this->throwIrreversibleMigrationException('Existing questionnaire data must not be dropped.');
    }
}