import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { Post } from '../models/post.model';

@Injectable({
  providedIn: 'root',
})
export class PostService {
  private apiUrl = "http://localhost:8080";
  constructor(private http: HttpClient) {}

  getFeed(): Observable<Post[]> {
    const token = localStorage.getItem("auth_token");

    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);

    return this.http.get<Post[]>(`${this.apiUrl}/feed`, {headers})
  }
}
