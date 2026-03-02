import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Comment {
  id: number;
  parentCommentId: number | null;
  content: string;
  authorName: string;
  authorId: number;
  createdAt: string;
  goodCounter: number;
  badCounter: number;
  whatCounter: number;
  replies?: Comment[];
}

@Injectable({
  providedIn: 'root',
})
export class CommentService {
  private apiUrl = 'http://localhost:8080/suberidts';
  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  getCommentsForPost(suberidtId: number, postId: number): Observable<Comment[]> {
    return this.http.get<Comment[]>(`${this.apiUrl}/${suberidtId}/posts/${postId}/comments/all`, {
      headers: this.getHeaders(),
    });
  }

  addComment(
    suberidtId: number,
    postId: number,
    parentCommentId: number | null = null,
    content: string,
  ): Observable<Comment> {
    return this.http.post<Comment>(
      `${this.apiUrl}/${suberidtId}/posts/${postId}/comments`,
      { content: content, parentCommentId: parentCommentId },
      {
        headers: this.getHeaders(),
      },
    );
  }

  deleteComment(suberidtId: number, postId: number, commentId: number): Observable<string> {
    return this.http.delete<string>(`${this.apiUrl}/${suberidtId}/posts/${postId}/comments/${commentId}`, {
      headers: this.getHeaders(),
      responseType: 'text' as 'json',
    });
  }
}
