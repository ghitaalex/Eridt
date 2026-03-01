import { Component, OnInit } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { Auth } from '../../services/auth';
import { Suberidt } from '../../services/suberidt';

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout implements OnInit {
  isSidebarOpen = false;
  communities: any[] = [];

  constructor(
    public Auth: Auth,
    private router: Router,
    private suberidtService: Suberidt,
  ) {}

  ngOnInit() {
    this.suberidtService.getAllSuberidts().subscribe({
      next: (data) => (this.communities = data),
    });
  }

  toggleSidebar() {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  logout() {
    this.Auth.logout();
    this.router.navigate(['/login']);
  }
}
