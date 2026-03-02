import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Suberidt } from '../../services/suberidt';
import { Post } from '../../models/post.model';
import { PostService } from '../../services/post';
import { DatePipe } from '@angular/common';
import { Reaction } from '../../services/reaction';
import { Auth } from '../../services/auth';

@Component({
  selector: 'app-community',
  imports: [RouterLink, DatePipe],
  templateUrl: './community.html',
  styleUrl: './community.css',
})
export class Community implements OnInit {
  communityId: number | null = null;
  communityName = '';
  communityTopic = '';
  posts: Post[] = [];
  isLoading = true;
  isJoined = false;
  isToggling = false;
  currentUserId: number | null = null;
  communityOwnerId: number | null = null;

  constructor(
    private route: ActivatedRoute,
    private suberidtService: Suberidt,
    private cdr: ChangeDetectorRef,
    private PostService: PostService,
    private reactionService: Reaction,
    private auth: Auth,
    private router: Router,
  ) {}

  ngOnInit() {
    this.currentUserId = this.auth.getCurrentId();

    this.route.paramMap.subscribe((params) => {
      const idParam = params.get('id');

      if (idParam) {
        this.communityId = +idParam;

        this.isLoading = true;
        this.posts = [];

        this.loadCommunityData();
      }
    });
  }

  loadCommunityData() {
    if (this.communityId === null) {
      return;
    }

    this.suberidtService.getAllSuberidts().subscribe({
      next: (data) => {
        if (data.length === 0) return;

        const current = data.find((c) => c.id == this.communityId);

        if (current) {
          this.communityName = current.name;
          this.communityTopic = current.topic;
          this.communityOwnerId = current.ownerId;
          this.cdr.detectChanges();
        } else {
          console.error('Could not find a community with ID:', this.communityId);
        }
      },
      error: (err) => console.error('Failed to fetch communities', err),
    });

    this.PostService.getPostsByCommunity(this.communityId).subscribe({
      next: (data) => {
        this.posts = data;
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to fetch posts', err);
        this.isLoading = false;
        this.cdr.detectChanges();
      },
    });

    this.suberidtService.checkMembership(this.communityId).subscribe({
      next: (data) => {
        this.isJoined = data;
        this.cdr.detectChanges();
      },
    });
  }

  toggleJoin() {
    if (this.communityId === null || this.isToggling) return;

    this.isToggling = true;

    this.suberidtService.toggleJoin(this.communityId).subscribe({
      next: (data) => {
        this.isJoined = !this.isJoined;
        this.isToggling = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to toggle join', err);
        this.isToggling = false;
      },
    });
  }

  reactToPost(post: Post, reaction: string, event: Event) {
    event.stopPropagation();
    if (this.communityId === null) return;

    this.reactionService.reactToPost(this.communityId, post.id, reaction).subscribe({
      next: () => this.loadCommunityData(),
      error: (err) => console.error('Failed to react', err),
    });
  }

  deleteCommunity() {
    if (this.communityId === null) return;

    if (confirm(`Are you absolutely sure you want to delete e/${this.communityName}? This will delete ALL posts and comments inside it permanently!`)) {
      this.suberidtService.deleteSuberidt(this.communityId).subscribe({
        next: () => {
          alert('Community deleted successfully.');
          this.router.navigate(['/']);
        },
        error: (err) => {
          console.error('Failed to delete community', err);
          alert('Failed to delete community. You might not have permission.');
        }
      });
    }
  }
}
