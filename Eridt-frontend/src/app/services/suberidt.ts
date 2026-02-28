import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Post } from '../models/post.model';

@Injectable({
  providedIn: 'root',
})
export class Suberidt {
  private apiUrl = 'http://localhost:8080/suberidts';

  constructor(private http: HttpClient) { }

  private getHeaders() : HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  createSuberidt(data: {name:string, description:string}): Observable<any> {
    return this.http.post<Post>(this.apiUrl, data, {headers: this.getHeaders()});
  }

  getAllSuberidts(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/all`, {headers: this.getHeaders()});
  }
}
