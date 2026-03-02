import { Component } from '@angular/core';
import { AuthService } from '../../../services/auth.service';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html'
})
export class LoginComponent {
  loginData = { email: '', password: '' };

  constructor(private authService: AuthService, private router: Router, private snackBar: MatSnackBar) {}

  onLogin() {
  this.authService.login(this.loginData).subscribe({
    next: (response) => {
      console.log('Login success:', response);  // "Login successful"
      this.router.navigate(['/dashboard']);
    },
    error: (error) => {
      console.error('Login failed:', error);
      this.snackBar.open('Login failed – check credentials', 'OK', { duration: 3000 });
    }
  });
}
goToRegister() {
    this.router.navigate(['/register']);
  }
}