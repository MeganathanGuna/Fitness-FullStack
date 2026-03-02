import { Component } from '@angular/core';
import { AuthService } from '../../../services/auth.service';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html'
})
export class RegisterComponent {
  registerData = {
    email: '',
    password: '',
    age: null,
    gender: '',
    heightCm: null,
    weightKg: null,
    fitnessGoal: '',
    preferences: ''
  };

  constructor(private authService: AuthService, private router: Router, private snackBar: MatSnackBar) {}

  onRegister() {
    this.authService.register(this.registerData).subscribe({
      next: () => {
        this.snackBar.open('Registration successful – please login', 'OK', { duration: 3000 });
        this.router.navigate(['/login']);
      },
      error: (err) => {
        console.error('Registration failed', err);
        this.snackBar.open('Registration failed – email may already exist', 'OK', { duration: 3000 });
      }
    });
  }
}