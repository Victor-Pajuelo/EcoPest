import { LanguageService, TranslatePipe } from './services/language';
import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterOutlet, TranslatePipe],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  readonly language = inject(LanguageService);
  readonly router = inject(Router);

  focusContent(event: Event): void {
    event.preventDefault();
    (event.currentTarget as HTMLElement).ownerDocument.getElementById('contenido')?.focus();
  }
}
