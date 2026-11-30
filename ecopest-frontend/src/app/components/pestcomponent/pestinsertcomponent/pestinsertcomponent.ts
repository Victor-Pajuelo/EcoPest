import { Router } from '@angular/router';
import { TranslatePipe } from '../../../services/language';
import { ChangeDetectorRef, Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { PestTypeDTO } from '../../../models/PestTypeDTO';
import { Pestservice } from '../../../services/pestservice';
import { SpeciesDTO } from '../../../models/SpeciesDTO';
import { Speciessearchcomponent } from '../speciessearchcomponent/speciessearchcomponent';

@Component({
  selector: 'app-pestinsertcomponent',
  imports: [TranslatePipe, ReactiveFormsModule, MatInputModule, MatFormFieldModule, MatButtonModule, MatSelectModule, Speciessearchcomponent],
  templateUrl: './pestinsertcomponent.html',
  styleUrl: './pestinsertcomponent.css',
})
export class Pestinsertcomponent {

  form: any
  mensaje: string = ''
  riesgos: any[] = [
    { value: 'BAJO', viewValue: 'Bajo' },
    { value: 'MEDIO', viewValue: 'Medio' },
    { value: 'ALTO', viewValue: 'Alto' },
    { value: 'CRITICO', viewValue: 'Crítico' },
  ];


  constructor(
    private router: Router,
    private s: Pestservice,
    private fb: FormBuilder,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      name: ['', [Validators.required]],
      riskLevel: ['', [Validators.required]],
      description: ['', [Validators.required]]
    })
  }

  insertarPlaga(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched()
      this.mensaje = 'Por favor, complete todos los campos correctamente!!'
      return
    }
    const dto: PestTypeDTO = {
      idPestType: null,
      name: this.form.value.name,
      riskLevel: this.form.value.riskLevel,
      description: this.form.value.description,
    }

    this.s.insertPest(dto).subscribe({
      next: () => {
        void this.router.navigateByUrl('/plagas/listar')
      },
      error: (error) => {
        this.mensaje = 'Error al registrar!!'
        this.cdr.detectChanges()
      }
    })
  }

  usarEspecie(especie: SpeciesDTO): void {
    const nombre = especie.commonName || especie.scientificName
    const descripcion = `${nombre} (${especie.scientificName}). Categoría: ${especie.rank}. Fuente: iNaturalist.`
    this.form.patchValue({ name: nombre, description: descripcion })
    this.mensaje = ''
  }
}
