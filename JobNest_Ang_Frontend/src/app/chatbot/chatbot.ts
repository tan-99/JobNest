import { Component } from '@angular/core';
import { ChatService } from '../chat-service';
import { CommonModule } from '@angular/common';

interface Job {
  name: string;
  company?: { name: string };
  locations?: { name: string }[];
  refs?: { landing_page: string };
}

@Component({
  selector: 'app-chatbot',
  templateUrl: './chatbot.html',
  styleUrls: ['./chatbot.css'],
  standalone: true,
  imports: [CommonModule]
})
export class Chatbot {
  chatOpen = false;
  resumeUploaded = false;
  loading = false;
  uploadedFileName = '';
  resumeInsights = '';
  recommendedJobs: Job[] = [];

  constructor(private chatService: ChatService) {}

  toggleChat(): void {
    this.chatOpen = !this.chatOpen;
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) {
      const file = input.files[0];
      this.uploadedFileName = file.name;
      this.resumeUploaded = true;
      this.recommendedJobs = [];
      this.uploadResume(file);
    }
  }

  uploadResume(file: File) {
    this.loading = true;
    this.chatService.uploadResume(file).subscribe({
      next: (res: string) => {
        this.resumeInsights = res;
        this.fetchJobsWithMuseLinks(res);
      },
      error: (err) => {
        console.error('Upload failed', err);
        this.loading = false;
        this.resumeUploaded = false;
      }
    });
  }

  // ✅ Flexible job parsing with regex
  parseJobsFromText(text: string): Job[] {
    const jobs: Job[] = [];

    // Matches: **Job Title, Location: City, State**
    const regex = /\*\*\s*(.*?),\s*Location:\s*(.*?)\s*\*\*/g;
    let match;

    while ((match = regex.exec(text)) !== null) {
      const title = match[1].trim();
      const location = match[2].trim();

      jobs.push({
        name: title,
        company: { name: '' },
        locations: [{ name: location }],
        refs: { landing_page: '#' }
      });
    }

    return jobs;
  }

  // 🔁 Replace placeholder links with Muse job URLs
  async fetchJobsWithMuseLinks(text: string) {
    const basicJobs = this.parseJobsFromText(text);
    const jobsWithLinks: Job[] = [];

    for (const job of basicJobs) {
      try {
        const resp: any = await this.chatService
          .searchMuseJob(job.name, job.locations?.[0]?.name || '')
          .toPromise();
        const first = resp.results?.[0];
        const landing = first?.refs?.landing_page || '#';

        jobsWithLinks.push({
          ...job,
          company: { name: first?.company?.name || 'Unknown' },
          refs: { landing_page: landing }
        });
      } catch {
        jobsWithLinks.push(job); // fallback
      }
    }

    this.recommendedJobs = jobsWithLinks;
    this.loading = false;
  }
}
