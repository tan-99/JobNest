import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { Chatbot } from '../chatbot/chatbot';
import { ApiCalls } from '../api-calls';

@Component({
  selector: 'app-home',
  standalone: true,
  templateUrl: './home.html',
  styleUrls: ['./home.css'],
  imports: [CommonModule, RouterModule, ReactiveFormsModule, Chatbot]
})
export class Home implements OnInit {
  recommendedJobs: any[] = [];
  loggedIn: boolean = false;

  constructor(private http: HttpClient,private apicall:ApiCalls) {}

  ngOnInit(): void {
    this.http.get<any>('https://www.themuse.com/api/public/jobs?page=1').subscribe({
      next: (res) => {
        this.recommendedJobs = res.results.slice(0, 6);
      },
      error: (err) => {
        console.error('Failed to load jobs:', err);
      }
    });
    this.apicall.getLoggedIn().subscribe(value=>
    {  this.loggedIn = value;

    }
    )
  }
}
