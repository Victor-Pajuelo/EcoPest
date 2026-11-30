import { inject } from '@angular/core';
import { LanguageService } from '../../../services/language';
import { TranslatePipe } from '../../../services/language';
import { Confirmservice } from '../../confirmdialog/confirmdialog'
import { DatePipe } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Loginservice } from '../../../services/loginservice';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { IncidentDTO } from '../../../models/IncidentDTO';
import { Incidentservice } from '../../../services/incidentservice';
import { Inspectionservice } from '../../../services/inspectionservice';
import { Pestservice } from '../../../services/pestservice';
import { Recommendationservice } from '../../../services/recommendationservice';
import { Businessservice } from '../../../services/businessservice';

@Component({
  selector: 'app-incidentlistcomponent',
  imports: [TranslatePipe, DatePipe, MatTableModule, MatPaginatorModule, MatIconModule, MatButtonModule, RouterLink, FormsModule],
  templateUrl: './incidentlistcomponent.html',
  styleUrl: './incidentlistcomponent.css',
})
export class Incidentlistcomponent implements OnInit {
  incidenteGenerado = 0;
  readonly language = inject(LanguageService);

  // ADMIN y SUPERVISOR pueden registrar y editar; solo ADMIN elimina
  puedeEscribir(): boolean {
    return this.loginS.puedeGestionarDatos();
  }


  // La columna ID (C1) no se muestra; el ID se ve en el detalle del incidente
  displayedColumns: string[] = ['empresa', 'C2', 'C3', 'C4', 'C5', 'C6', 'C7']
  dataSource: IncidentDTO[] = []
  cargando: boolean = true
  filtroStatus = ''
  get opcionesStatus(): string[] {
    return [...new Set(this.dataSource.map(item => String(item.status ?? '')).filter(Boolean))].sort()
  }
  terminoBusqueda: string = ''
  // Paginacion: 5 registros por pagina
  readonly tamPagina: number = 5
  pagina: number = 0
  filtroEmpresa: string = ''
  generando: boolean = false
  mensaje: string = ''
  inspecciones: any[] = []
  plagas: any[] = []
  empresas: any[] = []

  constructor(
    private loginS: Loginservice,
    private s: Incidentservice,
    private cdr: ChangeDetectorRef,
    private confirmS: Confirmservice,
    private inspectionS: Inspectionservice,
    private pestS: Pestservice,
    private recommendationS: Recommendationservice,
    private businessS: Businessservice
  ) { }

  ngOnInit(): void {
    this.obtenerIncidentes()
    this.inspectionS.getInspections().subscribe({
      next: data => {
        this.inspecciones = data
        this.cdr.detectChanges()
      }, error: err => {
      }
    })
    this.pestS.getPests().subscribe({
      next: data => {
        this.plagas = data
        this.cdr.detectChanges()
      }, error: err => {
      }
    })
    this.businessS.getBusinesses().subscribe({
      next: data => {
        this.empresas = data
        this.cdr.detectChanges()
      }, error: err => console.log(err)
    })
  }

  obtenerIncidentes(): void {
    this.s.getIncidents().subscribe({
      next: data => {
        this.cargando = false
        this.dataSource = data
        this.cdr.detectChanges()
      }, error: () => {
        this.cargando = false
        this.mensaje = 'No se pudieron cargar los datos. Intente nuevamente.'
        this.cdr.detectChanges()
      }
    })
  }

  eliminarIncidente(id: number): void {
    this.confirmS.preguntar(id).subscribe(ok => {
      if (!ok) {
        return
      }

      this.s.deleteIncident(id).subscribe({
        next: () => {
          this.mensaje = ''
          this.obtenerIncidentes()
          this.cdr.detectChanges()
        }, error: err => {
          this.mensaje = 'No se pudo eliminar: el registro está siendo usado por otro.'
          this.cdr.detectChanges()
        }
      })
    })
  }

  actualizarBusqueda(event: Event): void {
    if (event.target instanceof HTMLInputElement) {
      this.terminoBusqueda = event.target.value
      this.pagina = 0
    }
  }

  limpiarBusqueda(): void {
    this.terminoBusqueda = ''
    this.pagina = 0
  }

  // Si se borra o filtra y la pagina queda vacia, se muestra la ultima pagina con datos
  get paginaActual(): number {
    const ultima = Math.max(0, Math.ceil(this.filasFiltradas.length / this.tamPagina) - 1)
    return Math.min(this.pagina, ultima)
  }

  get filasPagina() {
    const inicio = this.paginaActual * this.tamPagina
    return this.filasFiltradas.slice(inicio, inicio + this.tamPagina)
  }

  cambiarPagina(event: PageEvent): void {
    this.pagina = event.pageIndex
  }

  get filasFiltradas(): IncidentDTO[] {
    const termino = this.terminoBusqueda.trim().toLocaleLowerCase()
    return this.dataSource.filter(incidente => {
      const inspeccion = this.inspecciones.find(item => item.idInspection === incidente.inspectionId)
      const coincideEmpresa = !this.filtroEmpresa ||
        String(inspeccion?.businessEntityId ?? '') === this.filtroEmpresa
      const coincideTexto = !termino || [
        incidente.companyName,
        incidente.idIncident,
        incidente.incidentDate,
        incidente.description,
        incidente.status,
        this.nombreInspeccion(incidente.inspectionId),
        this.nombrePlaga(incidente.pestTypeId)
      ].some(valor => String(valor ?? '').toLocaleLowerCase().includes(termino))
      return coincideEmpresa && coincideTexto &&
        (!this.filtroStatus || String(incidente.status ?? '') === this.filtroStatus)
    })
  }

  // Pide a la IA (Gemini) una recomendación para el incidente; el backend la guarda con origen IA
  generarRecomendacion(id: number): void {
    if (this.generando) {
      return
    }
    this.generando = true
    this.mensaje = 'Generando recomendación con IA...'
    this.recommendationS.generateWithAI(id).subscribe({
      next: () => {
        this.generando = false
        this.mensaje = 'Recomendación generada con IA para el incidente #{id}. Puede verla en Recomendaciones > Por empresa.'
        this.incidenteGenerado = id
        this.cdr.detectChanges()
      }, error: err => {
        this.generando = false
        if (err.status == 429) {
          this.mensaje = 'Se alcanzó el límite de uso de la IA (es gratuita y tiene tope). Intente de nuevo en un minuto o mañana.'
        } else {
          this.mensaje = 'No se pudo generar la recomendación con IA. Intente nuevamente en unos segundos.'
        }
        this.cdr.detectChanges()
      }
    })
  }

  nombreInspeccion(id: number | null): string {
    const x = this.inspecciones.find(item => item.idInspection === id)
    return x ? '#' + x.idInspection + ' - ' + x.inspectionDate : ''
  }

  nombrePlaga(id: number | null): string {
    const x = this.plagas.find(item => item.idPestType === id)
    return x ? x.name : ''
  }
}
