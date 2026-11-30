import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PestTypeDTO } from '../models/PestTypeDTO';
import { PestIdentifyRequestDTO } from '../models/PestIdentifyRequestDTO';
import { PestIdentifyResponseDTO } from '../models/PestIdentifyResponseDTO';
import { SpeciesDTO } from '../models/SpeciesDTO';


@Injectable({
  providedIn: 'root',
})
export class Pestservice {
  private apiURL = `${environment.base}/api/pest-types`;

  constructor(private http: HttpClient) {}

  // Fotos referenciales incluidas en el proyecto; no son evidencias de incidentes.
  fotoLocal(nombre: string): { url: string; autor: string; origen: string } | null {
    const fotos: Record<string, { url: string; autor: string; origen: string }> = {
      "moscas": {
            "url": "plagas/moscas.jpg",
            "autor": "no rights reserved",
            "origen": "https://www.inaturalist.org/observations/38917364"
      },
      "cucaracha": {
            "url": "plagas/cucaracha.jpg",
            "autor": "(c) Steve Kerr, some rights reserved (CC BY)",
            "origen": "https://www.inaturalist.org/observations/18782697"
      },
      "roedores": {
            "url": "plagas/roedores.jpg",
            "autor": "(c) Juan Carlos Caicedo Hernández, some rights reserved (CC BY)",
            "origen": "https://www.inaturalist.org/observations/133708756"
      },
      "polilla": {
            "url": "plagas/polilla.jpg",
            "autor": "(c) Gilles San Martin, some rights reserved (CC BY-SA)",
            "origen": "https://www.inaturalist.org/observations/39377392"
      },
      "hormigas": {
            "url": "plagas/hormigas.jpg",
            "autor": "no rights reserved",
            "origen": "https://www.inaturalist.org/observations/124844189"
      }
};
    const texto = nombre.toLocaleLowerCase();
    const clave = texto.includes('mosc') ? 'moscas' : texto.includes('cucarach') ? 'cucaracha'
      : texto.includes('roedor') || texto.includes('rata') ? 'roedores'
      : texto.includes('polilla') ? 'polilla' : texto.includes('hormig') ? 'hormigas' : '';
    return fotos[clave] ?? null;
  }

  getPests(): Observable<PestTypeDTO[]> {
    return this.http.get<PestTypeDTO[]>(this.apiURL);
  }

  getPestById(id: number): Observable<PestTypeDTO> {
    return this.http.get<PestTypeDTO>(`${this.apiURL}/${id}`);
  }

  insertPest(item: PestTypeDTO): Observable<PestTypeDTO> {
    return this.http.post<PestTypeDTO>(this.apiURL, item);
  }

  updatePest(item: PestTypeDTO): Observable<PestTypeDTO> {
    return this.http.put<PestTypeDTO>(this.apiURL, item);
  }

  deletePest(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiURL}/${id}`);
  }

  /** Busca especies en la API externa iNaturalist (a traves del backend). */
  searchSpecies(q: string): Observable<SpeciesDTO[]> {
    const params = new HttpParams().set('q', q);
    return this.http.get<SpeciesDTO[]>(`${this.apiURL}/species`, { params });
  }

  identifyPest(item: PestIdentifyRequestDTO): Observable<PestIdentifyResponseDTO> {
    return this.http.post<PestIdentifyResponseDTO>(`${this.apiURL}/identify`, item);
  }
}
