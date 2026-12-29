import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Hospital { id: number; nom: string; adresse: string; tel: string; serviceUrgenceDispo: boolean; }
interface Appointment { id: number; patientId: number; medecinId: number; hopitalId: number; hopitalNom: string; typeConsultation: string; statut: string; createdAt: string; }
interface Analysis { id: number; symptomes: string; niveauRisque: string; specialiteRecommandee: string; decisionProposee: string; }
type Section = 'hopitaux' | 'rendez-vous' | 'analyses';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  section: Section = 'hopitaux';
  hospitals: Hospital[] = [];
  appointments: Appointment[] = [];
  analyses: Analysis[] = [];
  search = '';
  emergencyOnly = false;
  loading = false;
  message = '';
  error = '';
  editingHospitalId: number | null = null;
  hospitalForm = { nom: '', adresse: '', tel: '', serviceUrgenceDispo: false };
  appointmentForm = { patientId: 1, medecinId: 1, hopitalId: 1, typeConsultation: '', statut: 'EN_ATTENTE' };
  analysisForm = { symptomes: '', niveauRisque: 'FAIBLE', specialiteRecommandee: '', decisionProposee: '' };

  constructor(private readonly http: HttpClient) {}

  ngOnInit(): void { void this.loadCurrent(); }

  async loadCurrent(): Promise<void> {
    this.loading = true;
    this.error = '';
    try {
      if (this.section === 'hopitaux') {
        const params: Record<string, string> = {};
        if (this.search.trim()) params['q'] = this.search.trim();
        if (this.emergencyOnly) params['serviceUrgenceDispo'] = 'true';
        this.hospitals = await this.http.get<Hospital[]>('/api/hopitaux', { params }).toPromise() ?? [];
      } else if (this.section === 'rendez-vous') {
        const [appointments, hospitals] = await Promise.all([
          this.http.get<Appointment[]>('/api/rendez-vous').toPromise(),
          this.http.get<Hospital[]>('/api/hopitaux').toPromise()
        ]);
        this.appointments = appointments ?? [];
        this.hospitals = hospitals ?? [];
      } else {
        this.analyses = await this.http.get<Analysis[]>('/api/analyses').toPromise() ?? [];
      }
    } catch (e) { this.showError(e); }
    finally { this.loading = false; }
  }

  async selectSection(section: Section): Promise<void> {
    this.section = section;
    this.message = '';
    this.search = '';
    this.emergencyOnly = false;
    await this.loadCurrent();
  }

  async saveHospital(): Promise<void> {
    try {
      if (this.editingHospitalId === null) await this.http.post('/api/hopitaux', this.hospitalForm).toPromise();
      else await this.http.put(`/api/hopitaux/${this.editingHospitalId}`, this.hospitalForm).toPromise();
      this.message = this.editingHospitalId === null ? 'Hôpital ajouté.' : 'Hôpital modifié.';
      this.resetHospital(); await this.loadCurrent();
    } catch (e) { this.showError(e); }
  }

  editHospital(hospital: Hospital): void {
    this.editingHospitalId = hospital.id;
    this.hospitalForm = { nom: hospital.nom, adresse: hospital.adresse, tel: hospital.tel ?? '', serviceUrgenceDispo: hospital.serviceUrgenceDispo };
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  async deleteHospital(id: number): Promise<void> {
    if (!window.confirm('Supprimer cet hôpital ?')) return;
    try { await this.http.delete(`/api/hopitaux/${id}`).toPromise(); this.message = 'Hôpital supprimé.'; await this.loadCurrent(); }
    catch (e) { this.showError(e); }
  }

  resetHospital(): void {
    this.editingHospitalId = null;
    this.hospitalForm = { nom: '', adresse: '', tel: '', serviceUrgenceDispo: false };
  }

  async saveAppointment(): Promise<void> {
    try { await this.http.post('/api/rendez-vous', this.appointmentForm).toPromise(); this.message = 'Rendez-vous créé.'; this.appointmentForm = { patientId: 1, medecinId: 1, hopitalId: 1, typeConsultation: '', statut: 'EN_ATTENTE' }; await this.loadCurrent(); }
    catch (e) { this.showError(e); }
  }

  async cancelAppointment(id: number): Promise<void> {
    try { await this.http.patch(`/api/rendez-vous/${id}/annulation`, {}).toPromise(); this.message = 'Rendez-vous annulé.'; await this.loadCurrent(); }
    catch (e) { this.showError(e); }
  }

  async saveAnalysis(): Promise<void> {
    try { await this.http.post('/api/analyses', this.analysisForm).toPromise(); this.message = 'Analyse enregistrée.'; this.analysisForm = { symptomes: '', niveauRisque: 'FAIBLE', specialiteRecommandee: '', decisionProposee: '' }; await this.loadCurrent(); }
    catch (e) { this.showError(e); }
  }

  async deleteAnalysis(id: number): Promise<void> {
    if (!window.confirm('Supprimer cette analyse enregistrée ?')) return;
    try { await this.http.delete(`/api/analyses/${id}`).toPromise(); this.message = 'Analyse supprimée.'; await this.loadCurrent(); }
    catch (e) { this.showError(e); }
  }

  private showError(error: unknown): void {
    const response = error as HttpErrorResponse;
    this.error = response.status === 0
      ? 'API inaccessible. Vérifiez que Medical Services Service fonctionne sur le port 8085.'
      : (typeof response.error?.message === 'string' ? response.error.message : `La requête a échoué (HTTP ${response.status}).`);
    this.message = '';
  }
}
