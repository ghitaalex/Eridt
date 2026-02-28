import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Auth } from '../../services/auth';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  credentials = { username: '', password: '' };
  errorMessage = '';
  successMessage = '';

  constructor(private auth: Auth, private router: Router) { }

  onSubmit() {
    this.auth.login(this.credentials).subscribe({
      next: (token) => {
        this.auth.saveToken(token);
        this.successMessage = 'Logged in successfully.';
        this.router.navigate(['/']);
      },
      error: (error) => {
        this.errorMessage = error;
      }
    });
  }
}
