import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private uploadUrl = 'http://localhost:8080/ai/api/gemini/uploadResume';

  constructor(private http: HttpClient) {}

  uploadResume(file: File): Observable<string> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(this.uploadUrl, formData, { responseType: 'text' });
  }

  searchMuseJob(title: string, location: string): Observable<any> {
    const params = new HttpParams()
      .set('page', '1')
      .set('query', title)
      .set('location', location);

    return this.http.get('https://www.themuse.com/api/public/jobs', { params });
  }
}
