import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, catchError, map, Observable, of, tap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ApiCalls {
  private loggedIn$ = new BehaviorSubject<boolean>(false);
  private username$ = new BehaviorSubject<string | null>(null);
  loggedIn: boolean = false;
  username: string | null = '';
  uid: number = 0;
  constructor(private httpClientService: HttpClient) { }


  registerUser(user: any): Observable<any> {
    return this.httpClientService.post("http://localhost:8080/register/api/v/user", user)
  }

  login(user: any): Observable<any> {
    return this.httpClientService.post<{ token: string }>(
      'http://localhost:8080/auth/api/v1/login',
      user
    ).pipe(
      tap(response => {
        // Store the token in local storage
        localStorage.setItem('token', response.token);
      this.checkAuthStatus().subscribe();

      })
    );
  }

  addBookmark(jobId: any): Observable<any> {
    // Get token from localStorage
    const token = localStorage.getItem('token'); 
    const headers = token
      ? new HttpHeaders({ Authorization: `Bearer ${token}` })
      : new HttpHeaders();
    return this.httpClientService.post<{ token: string }>(
      `http://localhost:8080/jobs/api/v1/bookmark/${jobId}`,
      this.uid, {
      headers: headers,
      responseType: 'json'
    }
    )
  }

  deleteBookmarkById(bookmarkId: any): void {
    const token = localStorage.getItem('token'); 
    const headers = token
      ? new HttpHeaders({ Authorization: `Bearer ${token}` })
      : new HttpHeaders();

    const params = new HttpParams().set("bookmarkId", bookmarkId);

    this.httpClientService.delete(
      `http://localhost:8080/bookmark/api/v1/deleteBookmark_id`,
      {
        headers: headers,
        params: params,
        responseType: 'text' as 'json' 
      }
    );
  }

  deleteBookmarkByJobId(userId: any, jobId: any): void {
    // Get token from localStorage
    const token = localStorage.getItem('token'); 
    const headers = token
      ? new HttpHeaders({ Authorization: `Bearer ${token}` })
      : new HttpHeaders();

    const params = new HttpParams().set("userId", userId).set("jobId", jobId);

    this.httpClientService.delete(
      `http://localhost:8080/bookmark/api/v1/deleteBookmark_jobId/${jobId}`,
      {
        headers: headers,
        params: params,
        responseType: 'text' as 'json'
      }
    );
  }

  checkAuthStatus(): Observable<boolean> {
    const token = localStorage.getItem('token'); 
    const headers = token
      ? new HttpHeaders({ Authorization: `Bearer ${token}` })
      : new HttpHeaders();


    return this.httpClientService.get<{ loggedIn: boolean; username?: string, uid: number }>(
      'http://localhost:8080/auth/api/v1/status',
      {
        headers: headers,
        responseType: 'json'

      }
    ).pipe(
      map(response => {        
        this.loggedIn$.next(response.loggedIn);
        this.username$.next(response.username? response.username:null);
        this.uid = response.uid
        return true;
      }),
      catchError(err => {
        this.loggedIn = false;
        this.username = null;
        return of(false);
      })
    );
  }

  logout(): void {
    this.loggedIn = false;
    this.username = null;
    this.uid = 0;
    localStorage.removeItem('token');
  }

   getUsername(): Observable<string|null> {
    return this.username$.asObservable();
  }
  getLoggedIn():Observable<boolean> {
    return this.loggedIn$.asObservable();

  }


}
