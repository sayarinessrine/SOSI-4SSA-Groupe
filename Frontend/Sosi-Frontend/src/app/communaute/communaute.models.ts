// Types renvoyés par COMMUNITY-SERVICE (les mêmes noms que les DTO Java).
export type Theme = 'STRESS_ANXIETE' | 'BIEN_ETRE' | 'MATERNITE' | 'MALADIE_CHRONIQUE' | 'AUTRE';
export type TypeReaction = 'SOUTIEN' | 'MERCI' | 'COURAGE';

export interface Groupe {
  id: string;
  nom: string;
  description: string | null;
  theme: Theme;
  statut: 'ACTIF' | 'ARCHIVE';
  createurId: string;
  dateCreation: string;
  nombreMembres: number;
  monRole: 'ADMIN' | 'MEMBRE' | null; // null : je ne suis pas membre
}
export interface GroupeForm { nom: string; description: string; theme: Theme; }

export interface Membre { utilisateurId: string; role: 'ADMIN' | 'MEMBRE'; dateAdhesion: string; }

export interface Publication {
  id: string;
  groupeId: string;
  auteurId: string;
  titre: string;
  contenu: string;
  statut: 'VISIBLE' | 'MASQUEE';
  datePublication: string;
  dateModification: string | null;
  nombreCommentaires: number;
  reactions: Partial<Record<TypeReaction, number>>;
  maReaction: TypeReaction | null;
}

export interface Commentaire { id: string; auteurId: string; contenu: string; dateCommentaire: string; }

export interface Signalement {
  id: string;
  publicationId: string;
  publicationTitre: string;
  publicationContenu: string;
  publicationStatut: 'VISIBLE' | 'MASQUEE';
  signaleurId: string;
  motif: string;
  statut: 'EN_ATTENTE' | 'ACCEPTE' | 'REJETE';
  dateSignalement: string;
}

export interface Recommandation { personnalise: boolean; motif: string; groupes: Groupe[]; }
export interface Regles { messageBienvenue: string; seuilSignalements: number; motsInterdits: string[]; }

export const THEMES: { valeur: Theme; label: string }[] = [
  { valeur: 'STRESS_ANXIETE', label: 'Stress et anxiété' },
  { valeur: 'BIEN_ETRE', label: 'Bien-être' },
  { valeur: 'MATERNITE', label: 'Maternité' },
  { valeur: 'MALADIE_CHRONIQUE', label: 'Maladie chronique' },
  { valeur: 'AUTRE', label: 'Autre' },
];
export const REACTIONS: { type: TypeReaction; icone: string; label: string }[] = [
  { type: 'SOUTIEN', icone: '🤝', label: 'Soutien' },
  { type: 'MERCI', icone: '🙏', label: 'Merci' },
  { type: 'COURAGE', icone: '💪', label: 'Courage' },
];

export function libelleTheme(theme: Theme): string {
  return THEMES.find((t) => t.valeur === theme)?.label ?? theme;
}
/** Le service envoie des dates UTC : le navigateur les affiche à l'heure locale. */
export function dateLisible(iso: string): string {
  return new Date(iso).toLocaleString('fr-FR', { dateStyle: 'medium', timeStyle: 'short' });
}
