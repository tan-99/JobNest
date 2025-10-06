import { Component, inject, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators, FormGroup, FormControl, ValidationErrors, AbstractControl } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ApiCalls } from '../api-calls';
import { HttpClient } from '@angular/common/http';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

@Component({
  selector: 'app-sign-up',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatCardModule,
    RouterModule,
    MatSnackBarModule
    ],
  templateUrl: 'sign-up.html',
  styleUrls: ['sign-up.css']
})
export class SignUp {

  user={
    uname:'',
    email:'',
    password:''
  }

  constructor(private http: HttpClient, private apicall: ApiCalls, private snackbar:MatSnackBar) {
  }
  passwordMatchValidator: Validators = (control: AbstractControl): ValidationErrors | null => {
    const password = control.get('password')?.value;
    const confirmPassword = control.get('confirmPassword')?.value;
    return password === confirmPassword ? null : { mismatch: true };
  };

  signUpForm = new FormGroup({
    fullName: new FormControl('', [Validators.required, Validators.minLength(3)]),
    email: new FormControl('', [Validators.required, Validators.email]),
    password: new FormControl('', [Validators.required, Validators.minLength(6)]),
    confirmPassword: new FormControl('', [Validators.required])
  }, this.passwordMatchValidator);

  get f() {
    return this.signUpForm.controls;
  }
  
  showToast(message: string, action = 'Close', duration = 6000) {
    this.snackbar.open(message, action, { 
      duration,
      horizontalPosition: 'right',
      verticalPosition: 'bottom',
    });
  }

 onSubmit() {
    if (this.signUpForm.valid) {
      const user = {
        uname: this.f['fullName'].value,
        email: this.f['email'].value,
        password: this.f['password'].value,
      };
      this.apicall.registerUser(user).subscribe({
        next: (response: any) => {
          this.showToast("User Registered Succesfully!");
        },
        error: (error: any) => {
          console.error("Error saving user data:", error);
          this.showToast("User Registration Failed.");
        }
      });
    } else {
      this.signUpForm.markAllAsTouched();
    }
  }
}
