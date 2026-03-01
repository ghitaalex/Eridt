import { Component, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import {PostService } from '../../services/post';
import { Post } from '../../models/post.model';
import { Suberidt } from '../../services/suberidt';

@Component({
  selector: 'app-home',
  imports: [DatePipe],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home implements OnInit {
  posts: Post[] = [];
  isLoading = true;
  constructor(private postService : PostService, private suberidt : Suberidt){}
  ngOnInit() {
    this.postService.getFeed().subscribe({
      next: data => {
        this.posts = data;
        this.isLoading = false;
      },
      error: err => {
        console.error("Failed to load feed: ", err);
        this.isLoading = false;}
    });
  }
}
