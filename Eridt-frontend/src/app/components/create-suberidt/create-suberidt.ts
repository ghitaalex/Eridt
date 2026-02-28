import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Suberidt } from '../../services/suberidt';
import { Router } from '@angular/router';

@Component({
  selector: 'app-create-suberidt',
  imports: [FormsModule],
  templateUrl: './create-suberidt.html',
  styleUrl: './create-suberidt.css',
})
export class CreateSuberidt {
  constructor(private suberidtService: Suberidt, private router: Router) { }
  suberidtData= {name: '', description: ''};
  errorMessage = '';
  isLoading = false;

  onSubmit() {
    this.isLoading = true;
    this.errorMessage = '';
    this.suberidtData.name = this.suberidtData.name.replace(/\s+/g, '');

    this.suberidtService.createSuberidt(this.suberidtData).subscribe({
      next: data => {
        this.router.navigate(['/']);
      },
      error: err => {
        console.error('Failed to create community:', err);
        this.errorMessage = 'Failed to create community. That name might already be taken!';
        this.isLoading = false;
      }
    })
  }
}
