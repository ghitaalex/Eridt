import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Suberidt } from '../../services/suberidt';
import { Post } from '../../models/post.model';
import { PostService } from '../../services/post';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-community',
  imports: [RouterLink, DatePipe],
  templateUrl: './community.html',
  styleUrl: './community.css',
})
export class Community implements OnInit {
  communityId: number | null = null;
  communityName= '';
  communityTopic = '';
  posts: Post[] = [];
  isLoading = true;
  constructor(private route : ActivatedRoute,
              private suberidtService : Suberidt,
              private cdr: ChangeDetectorRef,
              private PostService: PostService) { }

  ngOnInit() {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) this.communityId = +idParam;
    this.loadCommunityData();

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
        console.error("Failed to fetch posts", err);
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }
}
