import { Component } from '@angular/core';
import { Router, RouterLink, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  userData = {username: '', email: '', password: '' };
  errorMessage= '';
  successMessage= '';

  constructor(private auth: Auth, private router: Router) { }

  onSubmit() {
    this.errorMessage = '';
    this.successMessage = '';

    this.auth.register(this.userData).subscribe({
      next: () => {
        this.successMessage = 'Account created successfully. Redirecting to log in page';
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 2000);
      },
      error: (err) => {
        console.error('Registration Error:', err);

        this.errorMessage =
          typeof err.error === 'string'
            ? err.error
            : 'Registration failed. Username or email might be taken.';
      },
    });
  }
}
