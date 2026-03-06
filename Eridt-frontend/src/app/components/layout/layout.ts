import { ChangeDetectorRef, Component, OnInit, HostListener } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Auth } from '../../services/auth';
import { Suberidt } from '../../services/suberidt';
import { PostService } from '../../services/post';
import { Subject, debounceTime, distinctUntilChanged, forkJoin } from 'rxjs';

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, FormsModule],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout implements OnInit {
  isSidebarOpen = false;
  communities: any[] = [];

  searchQuery = new Subject<string>();
  searchResults: { communities: any[]; posts: any[] } = { communities: [], posts: [] };
  isSearching = false;
  showSearchDropdown = false;
  searchInput = '';

  constructor(
    public Auth: Auth,
    private router: Router,
    private suberidtService: Suberidt,
    private postService: PostService,
    private cdr: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    this.suberidtService.getAllSuberidts().subscribe({
      next: (data) => {
        this.communities = data;
        this.cdr.detectChanges();
      },
    });

    this.searchQuery
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
      )
      .subscribe((query) => {
        if (!query.trim()) {
          this.showSearchDropdown = false;
          this.searchResults = { communities: [], posts: [] };
          return;
        }

        this.isSearching = true;
        this.showSearchDropdown = true;

        forkJoin({
          communities: this.suberidtService.searchCommunities(query),
          posts: this.postService.searchPosts(query),
        }).subscribe({
          next: (results) => {
            this.searchResults = results;
            this.isSearching = false;
            this.cdr.detectChanges();
          },
          error: (err) => {
            console.error('Search failed', err);
            this.isSearching = false;
          },
        });
      });
  }

  onSearchInput(event: any) {
    this.searchQuery.next(event.target.value);
  }

  closeSearch() {
    this.showSearchDropdown = false;
    this.searchInput = ''; // Clear input
    this.searchResults = { communities: [], posts: [] };
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent) {
    const target = event.target as HTMLElement;
    if (!target.closest('.search-container')) {
      this.showSearchDropdown = false;
    }
  }

  toggleSidebar() {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  logout() {
    this.Auth.logout();
    this.router.navigate(['/login']);
  }

  get currentUsername(): string | null {
    return this.Auth.getCurrentUsername();
  }
}
