export interface Cycle {
  idCycle?: number;
  utilisatriceId: number;
  dateDebutM: string;
  datefinM?: string | null;
}

export interface Symptome {
  idSymptome?: number;
  cycleId: number;
  type: string;
  intensite: number;
  dateObservation: string;
}

export interface Prediction {
  idPrediction?: number;
  cycleId: number;
  dateProchaineMenstruation: string;
  dateOvulation: string;
  periodeFertileDebut: string;
  periodeFertileFin: string;
}
