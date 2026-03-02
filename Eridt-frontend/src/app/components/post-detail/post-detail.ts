import { ChangeDetectorRef, Component } from '@angular/core';
import { Post } from '../../models/post.model';
import { HttpClient } from '@angular/common/http';
import { Suberidt } from '../../services/suberidt';
import { PostService } from '../../services/post';
import { Comment, CommentService } from '../../services/comment';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Reaction } from '../../services/reaction';
import { Auth } from '../../services/auth';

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
  currentUserId: number | null = null;
  communityOwnerId: number | null = null;

  constructor(
    private postService: PostService,
    private cdr: ChangeDetectorRef,
    private commentService: CommentService,
    private suberidtService: Suberidt,
    private route: ActivatedRoute,
    private reactionService: Reaction,
    private auth: Auth,
    private router: Router,
  ) {}

  ngOnInit() {
    this.currentUserId = this.auth.getCurrentId();
    this.suberidtId = Number(this.route.snapshot.paramMap.get('communityId'));
    this.postId = Number(this.route.snapshot.paramMap.get('postId'));

    this.loadData();

    this.suberidtService.getAllSuberidts().subscribe((communities) => {
      const currentCommunity = communities.find((c) => c.id === this.suberidtId);
      if (currentCommunity) {
        this.communityOwnerId = currentCommunity.ownerId;
      }
    });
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

    this.isPosting = true;

    this.commentService
      .addComment(this.suberidtId, this.postId, this.parentCommentId, this.newCommentContent)
      .subscribe({
        next: () => {
          this.loadData();

          this.newCommentContent = '';
          this.isPosting = false;
          this.parentCommentId = null;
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

  deletePost() {
    if (!this.post) return;

    if (confirm('Are you sure you want to delete this post? This cannot be undone.')) {
      this.postService.deletePost(this.suberidtId, this.postId).subscribe({
        next: () => {
          alert('Post deleted successfully!');
          this.router.navigate(['/e', this.suberidtId]);
        },
        error: (err) => {
          console.error('Failed to delete post', err);
          alert('Failed to delete the post. You might not have permission.');
        },
      });
    }
  }

  deleteComment(commentId: number) {
    if (confirm('Are you sure you want to delete this comment?')) {
      this.commentService.deleteComment(this.suberidtId, this.postId, commentId).subscribe({
        next: () => {
          alert('Comment deleted successfully!');
          this.loadData();
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Failed to delete comment', err);
          alert('Failed to delete comment. You might not have permission.');
        },
      });
    }
  }
}
