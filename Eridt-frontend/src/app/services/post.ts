import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Post } from '../models/post.model';

@Injectable({
  providedIn: 'root',
})
export class PostService {
  private apiUrl = 'http://localhost:8080';
  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  uploadMedia(file: File): Observable<string> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post(`${this.apiUrl}/media/upload`, formData, {
      headers: this.getHeaders(),
      responseType: 'text',
    });
  }

  getFeed(): Observable<Post[]> {
    return this.http.get<Post[]>(`${this.apiUrl}/feed`, { headers: this.getHeaders() });
  }

  searchPosts(query: string): Observable<Post[]> {
    return this.http.get<Post[]>(`http://localhost:8080/search/posts?q=${query}`, {
      headers: this.getHeaders(),
    });
  }

  createPost(suberidtId: number, postData: { title: string; content: string }): Observable<any> {
    return this.http.post<Post>(`${this.apiUrl}/suberidts/${suberidtId}/posts`, postData, {
      headers: this.getHeaders(),
    });
  }

  getPostsByCommunity(suberidtId: number): Observable<Post[]> {
    return this.http.get<Post[]>(`${this.apiUrl}/suberidts/${suberidtId}/posts/all`, {
      headers: this.getHeaders(),
    });
  }

  getPostById(suberidtId: number, postId: number): Observable<Post> {
    return this.http.get<Post>(`${this.apiUrl}/suberidts/${suberidtId}/posts/${postId}`, {
      headers: this.getHeaders(),
    });
  }

  deletePost(suberidtId: number, postId: number): Observable<string> {
    return this.http.delete<string>(`${this.apiUrl}/suberidts/${suberidtId}/posts/${postId}`, {
      headers: this.getHeaders(),
      responseType: 'text' as 'json',
    });
  }
}
