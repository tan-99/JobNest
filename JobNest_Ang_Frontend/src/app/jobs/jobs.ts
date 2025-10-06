import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { ApiCalls } from '../api-calls';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
@Component({
  selector: 'app-jobs',
  standalone: true,
  imports: [CommonModule, MatIconModule, MatButtonModule, MatChipsModule, MatFormFieldModule, FormsModule, MatSnackBarModule, MatProgressSpinnerModule, MatPaginatorModule],
  templateUrl: './jobs.html',
  styleUrls: ['./jobs.css']
})
export class Jobs implements OnInit {
  private http = inject(HttpClient);
  private sanitizer = inject(DomSanitizer);

  // 🔄 State with signals
  jobs = signal<any[]>([]);
  selectedJobId = signal<number | null>(null);
  bookmarkedJobIds = signal<Set<number>>(new Set());
  totalJobs: number = 0;       // Total number of jobs available (from API)
  itemsPerPage: number = 20;   // Number of jobs per page (default to 20 or from API)
  pageIndex: number = 0;
  currentPage: number = 1;
  searchQuery = '';
  locationQuery = '';
  selectedCategory = '';
  selectedLevel = '';
  filteredJobs: any[] = [];
  bookmarkedJobs = new Set<number>();
  uniqueCategories: string[] = [];
  uniqueLevels: string[] = [];
  isLoading: boolean = true;
  constructor(private router: Router, private apicall: ApiCalls, private snackbar: MatSnackBar) { }
  ngOnInit() {
    this.apicall.checkAuthStatus().subscribe((loggedIn: any) => {
      if (loggedIn) {
        // show logged-in UI
        this.fetchBookmarkIds();
        this.fetchJobs();
      } else {
        // redirect to login
        alert("🚫 Oops! You need to log in before continuing. 🔐");
        this.router.navigate(['/login'])
      }
    });
  }

  fetchBookmarkIds(): void {
    const userId = this.apicall.uid;
    const token = localStorage.getItem('token'); // Get token from localStorage

    const bookmarkHeaders = new HttpHeaders({ Authorization: `Bearer ${token}` });
    const params = new HttpParams().set('userId', userId);

    this.http.get<any[]>('http://localhost:8080/bookmark/api/v1/getAllBookmarks', {
      headers: bookmarkHeaders,
      params: params,
      responseType: 'json'
    }).subscribe((bookmarkResponse: any[]) => {
      const bookmarkedIds = new Set<number>(
        bookmarkResponse.map(bookmark => bookmark.jobId)
      );
      this.bookmarkedJobIds.set(bookmarkedIds);
    });

  }

  fetchJobs(page: number = 1): void {
    const apiUrl = `http://localhost:8080/jobs/api/v1/page?page=${page}`;
    const token = localStorage.getItem('token'); // Get token from localStorage
    const headers = token
      ? new HttpHeaders({ Authorization: `Bearer ${token}` })
      : new HttpHeaders(); // empty headers if no token
    this.http.get<any>(apiUrl,
      {
        headers: headers,
        responseType: 'json' // 👈 Explicitly tell Angular to expect JSON

      }

    ).subscribe((response: { results: any[]; items_per_page: number; page: any; }) => {
      if (response?.results) {
        const jobsList: any[] = response.results;
        this.jobs.set(jobsList);
        this.filteredJobs = jobsList;
        this.selectedJobId.set(this.filteredJobs[0].id);

        this.totalJobs = 200;
        this.itemsPerPage = response.items_per_page || this.itemsPerPage;
        this.pageIndex = (response.page || 1) - 1;

        // Extract categories and levels
        this.uniqueCategories = [
          ...new Set(
            jobsList
              .flatMap((job) => job.categories?.map((c: any) => c.name) || [])
              .filter(Boolean)
          ),
        ];

        this.uniqueLevels = [
          ...new Set(
            jobsList
              .flatMap((job) => job.levels?.map((l: any) => l.name) || [])
              .filter(Boolean)
          ),
        ];
        this.isLoading = false;

      }
    }
    );
  }

  onPageChange(event: PageEvent) {
    this.pageIndex = event.pageIndex;
    this.itemsPerPage = event.pageSize;  // If you can change page size, else ignore
    this.currentPage = this.pageIndex + 1;

    this.fetchJobs(this.currentPage);
  }


  onSearchChange(): void {
    const title = this.searchQuery.toLowerCase().trim();
    const location = this.locationQuery.toLowerCase().trim();
    const category = this.selectedCategory.toLowerCase();
    const level = this.selectedLevel.toLowerCase();

    const allJobs = this.jobs();

    this.filteredJobs = allJobs.filter((job: { name: string; locations: { name: string; }[]; categories: { map: (arg0: (c: any) => any) => never[]; }; levels: { map: (arg0: (l: any) => any) => never[]; }; }) => {
      const jobTitle = job.name?.toLowerCase() || '';
      const jobLocation = job.locations?.[0]?.name?.toLowerCase() || '';
      const jobCategories: string[] = job.categories?.map((c: any) => c.name.toLowerCase()) || [];
     const jobLevels: string[] = job.levels?.map((l: any) => l.name.toLowerCase()) || [];

      const matchesTitle = jobTitle.includes(title);
      const matchesLocation = jobLocation.includes(location);
      const matchesCategory = category ? jobCategories.includes(category) : true;
      const matchesLevel = level ? jobLevels.includes(level) : true;

      return matchesTitle && matchesLocation && matchesCategory && matchesLevel;
    });



    // Automatically select the first matching job
    if (this.filteredJobs.length > 0) {
      this.selectedJobId.set(this.filteredJobs[0].id);
    } else {
      this.selectedJobId.set(null);
    }
  }
  hasSearchInput(): boolean {
    return (
      !!this.searchQuery.trim() ||
      !!this.locationQuery.trim() ||
      !!this.selectedCategory ||
      !!this.selectedLevel
    );


  }

  get selectedJob() {
    return this.jobs().find((job: { id: any; }) => job.id === this.selectedJobId());
  }

  selectJob(id: number): void {
    this.selectedJobId.set(id);
  }

  // ✅ Bookmark toggle using signal (reactive)
  toggleBookmark(jobId: number): void {
    const current = this.bookmarkedJobIds();
    const updated = new Set(current);

    if (updated.has(jobId)) {
      updated.delete(jobId);
      this.apicall.deleteBookmarkByJobId(this.apicall.uid, jobId);
      this.showToast("🚫 Bookmark deleted.");
    } else {
      updated.add(jobId);
      this.apicall.addBookmark(jobId).subscribe((response: any) => {
        this.showToast("✅ Added to your bookmarks!")
      });
    }

    this.bookmarkedJobIds.set(updated);
  }

  isBookmarked(jobId: number): boolean {
    return this.bookmarkedJobIds().has(jobId);
  }

  showToast(message: string, action = 'Close', duration = 3000) {
    this.snackbar.open(message, action, {
      duration,
      horizontalPosition: 'right',
      verticalPosition: 'bottom',
    });
  }

  // ✅ HTML sanitizer for job descriptions
  sanitize(html: string): SafeHtml {
    return this.sanitizer.bypassSecurityTrustHtml(html);
  }
}



