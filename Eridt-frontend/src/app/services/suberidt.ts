import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Post } from '../models/post.model';

@Injectable({
  providedIn: 'root',
})
export class Suberidt {
  private apiUrl = 'http://localhost:8080/suberidts';

  private communitiesSubject = new BehaviorSubject<any>([]);

  public communities$ = this.communitiesSubject.asObservable();

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  refreshCommunities() {
    this.http.get<any[]>(`${this.apiUrl}/all`, { headers: this.getHeaders() }).subscribe({
      next: (data) => this.communitiesSubject.next(data),
      error: (error) => console.error('Failed to refresh communities from server', error),
    });
  }

  createSuberidt(data: { name: string; topic: string }): Observable<any> {
    return this.http
      .post<Post>(this.apiUrl, data, { headers: this.getHeaders() })
      .pipe(tap(() => this.refreshCommunities()));
  }

  getAllSuberidts(): Observable<any[]> {
    if (this.communitiesSubject.value.length === 0) {
      this.refreshCommunities();
    }
    return this.communities$;
  }

  checkMembership(suberidtId: number): Observable<boolean> {
    return this.http.post<boolean>(
      `${this.apiUrl}/${suberidtId}/status`,
      {},
      { headers: this.getHeaders() },
    );
  }

  toggleJoin(suberidtId: number): Observable<string> {
    return this.http.post<string>(
      `${this.apiUrl}/${suberidtId}/join`,
      {},
      {
        headers: this.getHeaders(),
        responseType: 'text' as 'json',
      },
    );
  }

  searchCommunities(query: string): Observable<any[]> {
    return this.http.get<any[]>(`http://localhost:8080/search/communities?q=${query}`, {
      headers: this.getHeaders(),
    });
  }

  deleteSuberidt(id: number): Observable<string> {
    return this.http.delete<string>(`${this.apiUrl}/${id}`, {
      headers: this.getHeaders(),
      responseType: 'text' as 'json',
    });
  }
}
