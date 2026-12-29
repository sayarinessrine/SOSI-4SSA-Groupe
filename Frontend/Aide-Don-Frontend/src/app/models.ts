// Mêmes noms que les DTO du service aide-don-service.
export type StatutUrgence = 'EN_ATTENTE' | 'EN_COURS' | 'TRAITEE' | 'ANNULEE';
export type StatutDemande = 'OUVERTE' | 'SATISFAITE' | 'FERMEE';
export type TypeDemande = 'SANG' | 'ORGANE';
export type NiveauUrgence = 'FAIBLE' | 'MOYEN' | 'ELEVE' | 'CRITIQUE';
export type GroupeSanguin = 'O_NEG' | 'O_POS' | 'A_NEG' | 'A_POS' | 'B_NEG' | 'B_POS' | 'AB_NEG' | 'AB_POS';

export interface Position { latitude: number; longitude: number; }
export interface Hopital { id: number | null; nom: string; adresse: string; tel: string | null; }
export interface Urgence {
  idUrgence: number; nomUtilisateur?: string; dateUrgence: string; heureUrgence: string; message: string;
  latitude?: number; longitude?: number; statut: StatutUrgence; contactsPrevenus?: number; hopitaux?: Hopital[];
}
export interface Contact { idContact?: number; nom: string; lien: string | null; telephone: string; email: string | null; }
export interface DemandeRequest {
  typeDemande: TypeDemande; region: string; typeOrgane: string | null; groupeSanguin: GroupeSanguin | null;
  urgence: NiveauUrgence; idCentre: number | null;
}
export interface Demande extends DemandeRequest { idDemande: number; dateDemande: string; statut: StatutDemande; nomCentre: string | null; }
export interface CentreRequest {
  nom: string; adresse: string | null; region: string; telephone: string | null; horaire: string | null;
  latitude: number | null; longitude: number | null;
}
export interface Centre extends CentreRequest { idCentre: number; distanceKm: number | null; }
export interface DonneurRequest {
  nom: string; prenom: string; age: number | null; telephone: string; groupeSanguin: GroupeSanguin; region: string;
  donneurOrgane: boolean; disponible: boolean; dateDernierDon: string | null;
}
export interface Donneur extends DonneurRequest {
  idDonneur: number; groupeSanguinLabel: string; eligibleDonSang: boolean; prochainDonPossible: string;
}
export interface Notification { idNotification: number; titre: string; message: string; lue: boolean; dateCreation: string; }

export const GROUPES: { id: GroupeSanguin; label: string }[] = [
  { id: 'O_NEG', label: 'O-' }, { id: 'O_POS', label: 'O+' }, { id: 'A_NEG', label: 'A-' }, { id: 'A_POS', label: 'A+' },
  { id: 'B_NEG', label: 'B-' }, { id: 'B_POS', label: 'B+' }, { id: 'AB_NEG', label: 'AB-' }, { id: 'AB_POS', label: 'AB+' },
];
export const NIVEAUX: { id: NiveauUrgence; label: string }[] = [
  { id: 'FAIBLE', label: 'Faible' }, { id: 'MOYEN', label: 'Moyenne' }, { id: 'ELEVE', label: 'Élevée' }, { id: 'CRITIQUE', label: 'Critique' },
];
export const STATUTS: Record<StatutUrgence | StatutDemande, string> = {
  EN_ATTENTE: 'En attente', EN_COURS: 'En cours', TRAITEE: 'Traitée', ANNULEE: 'Annulée',
  OUVERTE: 'Ouverte', SATISFAITE: 'Satisfaite', FERMEE: 'Fermée',
};
