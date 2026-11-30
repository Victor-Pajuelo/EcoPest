import { effect, inject, Injectable, signal } from '@angular/core';
import { Title } from '@angular/platform-browser';
import { RouterStateSnapshot, TitleStrategy } from '@angular/router';
import { LanguageService } from './language';

@Injectable()
export class LocalizedTitle extends TitleStrategy {
  private readonly title = inject(Title);
  private readonly language = inject(LanguageService);
  private readonly routeTitle = signal('EcoPest');

  constructor() {
    super();
    effect(() => {
      const title = this.routeTitle();
      this.title.setTitle(title === 'EcoPest' ? title : this.language.translate(title) + ' · EcoPest');
    });
  }

  override updateTitle(snapshot: RouterStateSnapshot): void {
    this.routeTitle.set(this.buildTitle(snapshot) ?? 'EcoPest');
  }
}
