import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ApiCalls } from '../api-calls';
// Angular Material imports:
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatButtonModule,
    MatSnackBarModule
  ],
  templateUrl: 'login.html',
  styleUrls: ['login.css']
})
export class Login {
  loginForm: FormGroup;
  errorMessage: string = "";
  submitted: boolean = false;
  constructor(private fb: FormBuilder, private router: Router, private apicall: ApiCalls, private snackbar: MatSnackBar) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required] 
    });
  }



  get f() {
    return this.loginForm.controls;
  }

  showToast(message: string, action = 'Close', duration = 6000) {
    this.snackbar.open(message, action, {
      duration,
      horizontalPosition: 'left',
      verticalPosition: 'bottom',
    });
  }

  onSubmit() {
    this.submitted = true;
    if (this.loginForm.invalid) {
      this.errorMessage = 'Please enter valid email and password';
      return;
    }

    const loggedinUser = {
      email: this.f['email'].value,
      password: this.f['password'].value,
    };

    this.apicall.login(loggedinUser).subscribe({
      next: (response: any) => {
        this.showToast("🎉 Welcome back! We've missed you! 💼");
        this.router.navigate(['/home']);
      },
      error: (error: { error: { message: string; }; }) => {
        console.error('Login failed:', error);
        this.errorMessage =
          error.error?.message || 'Invalid email or password.';

        this.showToast(this.errorMessage);
      },
    });
  }
}



