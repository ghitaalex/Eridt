import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class Reaction {
  private apiUrl = 'http://localhost:8080/suberidts';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  reactToPost(suberidtId: number, postId: number, reaction: string): Observable<string> {
    return this.http.post(
      `${this.apiUrl}/${suberidtId}/posts/${postId}/react`,
      { reaction: reaction },
      { headers: this.getHeaders(), responseType: 'text' },
    );
  }

  reactToComment(suberidtId: number, postId: number, commentId: number, reaction: string): Observable<string> {
    return this.http.post(
      `${this.apiUrl}/${suberidtId}/posts/${postId}/comments/${commentId}/react`,
      { reaction: reaction },
      { headers: this.getHeaders(), responseType: 'text'},
    );
  }
}
