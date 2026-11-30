export class IncidentDTO {
    companyName?: string | null;
  idIncident: number | null = null;
  incidentDate: string = '';
  description: string = '';
  status: string = '';
  inspectionId: number | null = null;
  pestTypeId: number | null = null;
}
