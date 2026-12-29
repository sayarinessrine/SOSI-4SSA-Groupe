export interface Prediction {
  id: number;
  idQuestionnaire: number;
  predictedStressType: 'NO_STRESS' | 'EUSTRESS' | 'DISTRESS';
  predictedLabel: string;
  confidenceScore: number;
  scoreStress: number;
  modelVersion: string;
  recommendations: string[];
  createdAt: string;
}

export interface Evolution {
  tendance: 'EN_BAISSE' | 'EN_HAUSSE' | 'STABLE' | 'PAS_ASSEZ_DE_DONNEES';
  variation: number;
  points: Array<{ date: string; scoreStress: number; type: string }>;
}

export interface Questionnaire {
  gender?: 'HOMME' | 'FEMME' | null;
  age?: number | null;
  stressExperience: number;
  anxietyTension: number;
  sleepProblems: number;
  restlessness: number;
  headaches: number;
  irritability: number;
  concentrationProblems: number;
  sadnessLowMood: number;
  healthIssues: number;
  lonelinessIsolation: number;
  academicOverload: number;
  peerCompetition: number;
  relationshipStress: number;
  workEnvironment: number;
  lackRelaxationTime: number;
  homeEnvironment: number;
  classAttendance: number;
  weightChanges: number;
}
