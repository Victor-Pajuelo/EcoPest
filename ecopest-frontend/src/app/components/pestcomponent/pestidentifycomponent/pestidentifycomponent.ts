import { TranslatePipe } from '../../../services/language';
import { ChangeDetectorRef, Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { PestIdentifyRequestDTO } from '../../../models/PestIdentifyRequestDTO';
import { Pestservice } from '../../../services/pestservice';

@Component({
  selector: 'app-pestidentifycomponent',
  imports: [TranslatePipe, ReactiveFormsModule, MatInputModule, MatFormFieldModule, MatButtonModule, MatIconModule],
  templateUrl: './pestidentifycomponent.html',
  styleUrl: './pestidentifycomponent.css',
})
export class Pestidentifycomponent {

  form: any
  mensaje: string = ''
  resultado: string = ''
  nombreImagen: string = ''
  imagenBase64: string = ''
  tipoImagen: string = ''
  consultando: boolean = false
  leyendoImagen: boolean = false

  constructor(
    private s: Pestservice,
    private fb: FormBuilder,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.fb.group({
      text: ['']
    })
  }

  // Cuando el usuario elige una foto, la convertimos a base64 (texto) para enviarla en el JSON
  elegirImagen(event: any): void {
    if (this.consultando) return
    this.imagenBase64 = ''
    this.tipoImagen = ''
    this.nombreImagen = ''
    const archivo = event.target.files[0]
    if (!archivo) {
      return
    }
    // La IA tiene tope de uso: solo se aceptan imágenes de hasta 2 MB
    if (archivo.size > 2 * 1024 * 1024) {
      this.mensaje = 'La imagen pesa más de 2 MB, elija una más liviana'
      return
    }
    if (!['image/jpeg', 'image/png', 'image/webp'].includes(archivo.type)) {
      this.mensaje = 'Elija una imagen JPG, PNG o WEBP'
      return
    }
    this.mensaje = ''
    this.leyendoImagen = true
    const lector = new FileReader()
    lector.onerror = () => {
      this.leyendoImagen = false
      this.mensaje = 'No se pudo leer la imagen'
      this.cdr.detectChanges()
    }
    lector.onload = () => {
      this.leyendoImagen = false
      const url = String(lector.result)
      this.imagenBase64 = url.split(',')[1]
      this.tipoImagen = archivo.type
      this.nombreImagen = archivo.name
      this.cdr.detectChanges()
    }
    lector.readAsDataURL(archivo)
  }

  identificar(): void {
    if (this.consultando || this.leyendoImagen) return
    this.mensaje = ''
    this.resultado = ''

    if (!String(this.form.value.text ?? '').trim() && this.imagenBase64 == '') {
      this.mensaje = 'Escriba una descripción o elija una imagen de la plaga'
      return
    }

    const dto: PestIdentifyRequestDTO = {
      text: this.form.value.text,
      imageBase64: this.imagenBase64,
      mimeType: this.tipoImagen
    }

    this.consultando = true
    this.mensaje = 'Consultando a la IA...'
    this.s.identifyPest(dto).subscribe({
      next: data => {
        this.consultando = false
        this.mensaje = ''
        this.resultado = data.answer
        this.cdr.detectChanges()
      }, error: err => {
        this.consultando = false
        if (err.status == 429) {
          this.mensaje = 'Se alcanzó el límite de uso de la IA (es gratuita y tiene tope). Intente de nuevo en un minuto o mañana.'
        } else {
          this.mensaje = 'No se pudo identificar la plaga, intente nuevamente'
        }
        this.cdr.detectChanges()
      }
    })
  }
}
