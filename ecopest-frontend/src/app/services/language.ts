import { english } from './english';
import { DOCUMENT } from '@angular/common';
import { inject, Injectable, Pipe, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class LanguageService {
  private readonly document = inject(DOCUMENT);
  private readonly current = signal(this.document.defaultView?.localStorage.getItem('ecopest-language') === 'en-US' ? 'en-US' : 'es-419');
  readonly locale = this.current.asReadonly();

  constructor() {
    this.document.documentElement.lang = this.locale();
  }

  set(locale: string): void {
    const language = locale === 'en-US' ? 'en-US' : 'es-419';
    this.current.set(language);
    this.document.documentElement.lang = language;
    this.document.defaultView?.localStorage.setItem('ecopest-language', language);
  }

  translate(text: string | null | undefined, params: Record<string, string | number> = {}): string {
    if (text == null) return '';
    const translated = this.locale() === 'en-US' ? (Object.hasOwn(english, text) ? english[text] : text) : text;
    return translated.replace(/\{(\w+)\}/g, (placeholder, name) => String(params[name] ?? placeholder));
  }
}

@Pipe({ name: 'translate', pure: false })
export class TranslatePipe {
  private readonly language = inject(LanguageService);

  transform(text: string | null | undefined, params?: Record<string, string | number>): string {
    return this.language.translate(text, params);
  }
}
