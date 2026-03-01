import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import {Register} from './components/register/register';
import { Layout } from './components/layout/layout';
import { Home } from './components/home/home';
import { CreateSuberidt } from './components/create-suberidt/create-suberidt';
import { CreatePost } from './components/create-post/create-post';
import { Community } from './components/community/community';
import { PostDetail } from './components/post-detail/post-detail';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  {
    path: '',
    component: Layout,
    children: [
      { path: '', component: Home },
      { path: 'create-community', component: CreateSuberidt },
      { path: 'e/:id', component: Community },
      { path: 'e/:id/submit', component: CreatePost },
      { path: 'e/:communityId/comments/:postId', component: PostDetail },
    ],
  },
];
