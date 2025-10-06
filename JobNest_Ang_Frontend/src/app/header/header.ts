import { CommonModule } from '@angular/common';
import { Component, OnInit, Renderer2 } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiCalls } from '../api-calls';
import { ChangeDetectorRef } from '@angular/core';

@Component({
  selector: 'app-header',
  templateUrl: './header.html',
  styleUrls: ['./header.css'],
  imports: [CommonModule, ReactiveFormsModule, RouterLink]
})


export class Header implements OnInit {
  theme: 'light-theme' | 'dark-theme' = 'light-theme';
  username: any;
  loggedIn: any;

  constructor(private renderer: Renderer2, private apicall: ApiCalls, private cdRef: ChangeDetectorRef, private router: Router) { 

  }
  ngOnInit(): void {
    // Load saved theme from localStorage
    const savedTheme = localStorage.getItem('theme') as 'light-theme' | 'dark-theme';
    if (savedTheme) {
      this.theme = savedTheme;
    }  
    this.apicall.checkAuthStatus().subscribe();

     this.apicall.getLoggedIn().subscribe(value => {
    this.loggedIn = value;
  });


   this.apicall.getUsername().subscribe(value => {
    this.username = value;
  });

  }

  logout(): void {
    this.apicall.logout();
  this.router.navigate(['/login']).then(() => {
    location.reload();
  });
  }


}
