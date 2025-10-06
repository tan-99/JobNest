import { Routes } from '@angular/router';
import { Home } from './home/home';
import { Bookmark } from './bookmark/bookmark';
import { Jobs } from './jobs/jobs';
import { Login } from './login/login';
import { SignUp } from './sign-up/sign-up';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: Home },
  { path: 'jobs', component: Jobs },
  { path: 'jobs/:id', component: Jobs },
  {
    path: 'bookmark',
    component: Bookmark
  },
  { path: 'signup', component: SignUp },
  { path: 'login', component: Login },
  { path: '**', redirectTo: 'home' }  
];
