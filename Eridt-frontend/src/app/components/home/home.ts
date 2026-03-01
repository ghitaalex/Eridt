import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import {PostService } from '../../services/post';
import { Post } from '../../models/post.model';
import { Suberidt } from '../../services/suberidt';
import { RouterLink } from '@angular/router';
import { Reaction } from '../../services/reaction';

@Component({
  selector: 'app-home',
  imports: [DatePipe, RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home implements OnInit {
  posts: Post[] = [];
  isLoading = true;
  constructor(
    private postService: PostService,
    private suberidt: Suberidt,
    private cdr: ChangeDetectorRef,
    private reactionService: Reaction
  ) {}

  reactToPost(post: Post, reaction: string, event: Event) {
    event.stopPropagation(); // Prevents navigating to the post when clicking the button

    this.reactionService.reactToPost(post.suberidtId, post.id, reaction).subscribe({
      next: () => this.ngOnInit(), // Re-run ngOnInit to fetch the updated counters!
      error: (err) => console.error('Failed to react', err),
    });
  }
  ngOnInit() {
    this.postService.getFeed().subscribe({
      next: (data) => {
        this.posts = data;
        this.isLoading = false;

        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to load feed: ', err);
        this.isLoading = false;

        this.cdr.detectChanges();
      },
    });
  }
}
