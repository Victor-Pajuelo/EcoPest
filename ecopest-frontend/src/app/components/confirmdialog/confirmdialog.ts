import { TranslatePipe } from '../../services/language';
import { Component, Inject, Injectable } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule } from '@angular/material/dialog';
import { Observable } from 'rxjs';

// Cuadro de confirmacion de Material (reemplaza al window.confirm del navegador)
@Component({
  selector: 'app-confirmdialog',
  standalone: true,
  imports: [MatDialogModule, MatButtonModule, TranslatePipe],
  template: `
    <h2 mat-dialog-title>{{ 'Confirmar eliminación' | translate }}</h2>
    <mat-dialog-content>{{ '¿Seguro que deseas eliminar el registro #{id}? Esta acción no se puede deshacer.' | translate:{ id: data.id } }}</mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="false">{{ 'Cancelar' | translate }}</button>
      <button mat-flat-button color="warn" [mat-dialog-close]="true">{{ 'Eliminar' | translate }}</button>
    </mat-dialog-actions>
  `,
})
export class Confirmdialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: { id: number }) {}
}

// Servicio para abrir el cuadro desde cualquier lista
@Injectable({ providedIn: 'root' })
export class Confirmservice {
  constructor(private dialog: MatDialog) {}

  preguntar(id: number): Observable<boolean> {
    return this.dialog.open(Confirmdialog, { data: { id }, autoFocus: 'button', restoreFocus: true, width: '380px' }).afterClosed();
  }
}
