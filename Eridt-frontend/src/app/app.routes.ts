import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import {Register} from './components/register/register';
import { Layout } from './components/layout/layout';
import { Home } from './components/home/home';
import { CreateSuberidt } from './components/create-suberidt/create-suberidt';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  {
    path: '',
    component: Layout,
    children: [
      { path: '', component: Home },
      { path: 'create-community', component: CreateSuberidt },
    ],
  },
];
