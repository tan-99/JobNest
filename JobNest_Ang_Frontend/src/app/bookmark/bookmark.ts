import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterModule } from '@angular/router';
import { ApiCalls } from '../api-calls';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

@Component({
  selector: 'app-bookmark',
  imports: [
    RouterModule,
    CommonModule,
    MatCardModule,
    MatIconModule,
    MatButtonModule,
    MatGridListModule,
    MatSnackBarModule
  ],
  templateUrl: './bookmark.html',
  styleUrl: './bookmark.css'
})
export class Bookmark {
  private http = inject(HttpClient)
  constructor(private router: Router, private apicall: ApiCalls, private snackbar: MatSnackBar) { }
  ngOnInit() {
    this.apicall.checkAuthStatus().subscribe(loggedIn => {
      if (loggedIn) {
        // show logged-in UI
        this.fetchBookmarks();
      } else {
        // redirect to login
        alert("🚫 Oops! You need to log in before continuing. 🔐");
        this.router.navigate(['/login'])
      }
    });
  }

  jobs: any[] = [];


  fetchBookmarks(): void {
    // Get token from localStorage
    const token = localStorage.getItem('token'); 
    const headers = token
      ? new HttpHeaders({ Authorization: `Bearer ${token}` })
      : new HttpHeaders(); 

    const params = new HttpParams().set("userId", this.apicall.uid);

    this.http.get<any>(`http://localhost:8080/bookmark/api/v1/getAllBookmarks`,
      {
        headers: headers,
        params: params,
        responseType: 'json',
      }

    ).subscribe(response => {
      if (response) {

        const jobsList: any[] = response;
        this.jobs = jobsList
      }
    });
  }

  deleteBookmark(bmark_id: any): void {
    this.jobs = this.jobs.filter(job => job.id !== bmark_id);
    this.apicall.deleteBookmarkById(bmark_id);
    this.showToast("🚫 Bookmark deleted.");
  }

  openJobLink(url: string): void {
    if (url) {
      window.open(url, '_blank'); // Opens in new tab
    }
  }

  showToast(message: string, action = 'Close', duration = 3000) {
    this.snackbar.open(message, action, {
      duration,
      horizontalPosition: 'right',
      verticalPosition: 'bottom',
    });
  }
}

