import { LanguageService, TranslatePipe } from '../../services/language';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Loginservice } from '../../services/loginservice';
import { LoginRequestDTO } from '../../models/LoginRequestDTO';

@Component({
  selector: 'app-logincomponent',
  imports: [TranslatePipe, 
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatSnackBarModule,
    RouterLink,
  ],
  templateUrl: './logincomponent.html',
  styleUrl: './logincomponent.css',
})
export class Logincomponent implements OnInit {
  private readonly language = inject(LanguageService);
  form: FormGroup;
  ocultar: boolean = true;
  cargando = signal(false);
  sesionExpirada: boolean = false;

  constructor(
    private loginS: Loginservice,
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
    private snack: MatSnackBar
  ) {
    this.form = this.fb.group({
      username: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.maxLength(100)]],
    });
  }

  ngOnInit(): void {
    // Llega con ?expirada=1 cuando el token vencio
    this.sesionExpirada = this.route.snapshot.queryParamMap.has('expirada');
    // Si ya tiene sesion, no tiene sentido mostrar el login
    if (this.loginS.verificar()) {
      this.router.navigateByUrl(this.destino());
    }
  }

  // Solo rutas internas: el login regresa a la pantalla que el usuario queria abrir.
  destino(): string {
    const volver = this.route.snapshot.queryParamMap.get('volver') ?? '/dashboard';
    return volver.startsWith('/') && !volver.startsWith('//') && !volver.includes('\\')
      && !volver.startsWith('/login') ? volver : '/';
  }

  ingresar(): void {
    if (this.cargando()) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const request = new LoginRequestDTO();
    request.username = this.form.value.username;
    request.password = this.form.value.password;

    this.cargando.set(true);
    this.loginS.login(request).subscribe({
      next: () => {
        this.cargando.set(false);
        this.router.navigateByUrl(this.destino());
      },
      error: (err) => {
        this.cargando.set(false);
        const msg =
          err.status === 401
            ? 'Correo o contraseña incorrectos'
            : 'No se pudo conectar con el servidor';
        this.snack.open(this.language.translate(msg), this.language.translate('Cerrar'), { duration: 4000 });
      },
    });
  }
}
