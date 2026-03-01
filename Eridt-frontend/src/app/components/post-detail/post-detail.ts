import { ChangeDetectorRef, Component } from '@angular/core';
import { Post } from '../../models/post.model';
import { HttpClient } from '@angular/common/http';
import { Suberidt } from '../../services/suberidt';
import { PostService } from '../../services/post';
import { Comment, CommentService } from '../../services/comment';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Reaction } from '../../services/reaction';

@Component({
  selector: 'app-post-detail',
  imports: [DatePipe, RouterLink, FormsModule, NgTemplateOutlet],
  templateUrl: './post-detail.html',
  styleUrl: './post-detail.css',
})
export class PostDetail {
  suberidtId!: number;
  postId!: number;

  comments: Comment[] = [];
  topLevelComments: Comment[] = [];
  post: Post | null = null;

  newCommentContent = '';
  isLoading = true;
  isPosting = false;

  parentCommentId: number | null = null;

  constructor(
    private postService: PostService,
    private cdr: ChangeDetectorRef,
    private commentService: CommentService,
    private route: ActivatedRoute,
    private reactionService: Reaction
  ) {}

  ngOnInit() {
    this.suberidtId = Number(this.route.snapshot.paramMap.get('communityId'));
    this.postId = Number(this.route.snapshot.paramMap.get('postId'));

    this.loadData();
  }

  loadData() {
    this.postService.getPostById(this.suberidtId, this.postId).subscribe({
      next: (data) => {
        this.post = data;
        this.cdr.detectChanges();
      },
    });

    this.commentService.getCommentsForPost(this.suberidtId, this.postId).subscribe({
      next: (data) => {
        this.comments = data;
        this.topLevelComments = this.buildCommentTree(data);
        this.isLoading = false;
        this.cdr.detectChanges();
      },
    });
  }

  submitComment() {
    if (!this.newCommentContent.trim()) return;

    this.isLoading = true;

    this.commentService
      .addComment(this.suberidtId, this.postId, this.parentCommentId, this.newCommentContent)
      .subscribe({
        next: (data) => {
          if (this.parentCommentId === null) {
            this.comments.unshift(data);
          } else {
            this.loadData();
          }

          this.newCommentContent = '';
          this.isPosting = false;
          this.parentCommentId = null;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Failed to add comment', err);
          this.isPosting = false;
        },
      });
  }

  reactToPost(reaction: string) {
    if (!this.post) return;
    this.reactionService.reactToPost(this.suberidtId, this.postId, reaction).subscribe({
      next: () => this.loadData(), // Refetch the post to get the new counters
    });
  }

  reactToComment(commentId: number, reaction: string) {
    this.reactionService
      .reactToComment(this.suberidtId, this.postId, commentId, reaction)
      .subscribe({
        next: () => this.loadData(), // Refetch the comments to get the new counters
      });
  }

  setReplyTo(commentId: number) {
    this.parentCommentId = commentId;
  }

  cancelReply() {
    this.parentCommentId = null;
  }

  buildCommentTree(flatComments: Comment[]): Comment[] {
    const commentMap = new Map<number, Comment>();
    const topLevel: Comment[] = [];

    flatComments.forEach((c) => {
      c.replies = [];
      commentMap.set(c.id, c);
    });

    flatComments.forEach((c) => {
      if (c.parentCommentId) {
        const parent = commentMap.get(c.parentCommentId);
        if (parent) {
          parent.replies!.push(c);
        }
      } else {
        topLevel.push(c);
      }
    });

    return topLevel;
  }
}
