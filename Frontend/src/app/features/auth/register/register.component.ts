import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './register.component.html'
})
export class RegisterComponent {
  form: FormGroup;
  loading = false;
  submitted = false;
  error: string | null = null;
  success: string | null = null;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.form = this.fb.group({
      username: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email]],
      address: ['', [Validators.required]],
      dateOfBirth: ['', [Validators.required]]
    });
  }

  get f() { return this.form.controls; }

  onSubmit() {
    this.submitted = true;
    this.error = null;
    this.success = null;

    if (this.form.invalid) {
      return;
    }

    this.loading = true;
    this.authService.register(this.form.value).subscribe(
      () => {
        this.loading = false;
        this.success = 'Registration submitted. You can now sign in.';
      },
      error => {
        this.loading = false;
        this.error = error?.error?.message || 'Registration failed. Please try again.';
      }
    );
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }
}
