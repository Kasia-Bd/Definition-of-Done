import { Routes } from '@angular/router';
import { SentenceListComponent } from './sentence-module/sentence-list/sentence-list.component';
import { LoginComponent } from './login-module/login/login.component';
import { RegisterComponent } from './login-module/register/register.component';
import { SentenceDetailComponent } from "./sentence-module/sentence-detail/sentence-detail.component";
import { HomeComponent } from "./home-module/home/home.component";
import { ProjectsComponent } from "./projects-module/projects/projects.component";
import { ProjectDetailComponent } from "./projects-module/project-detail/project-detail.component";
import {ResetPasswordComponent} from "./login-module/reset-password/reset-password.component";
import {ChangePasswordComponent} from "./login-module/change-password/change-password.component";
import {AuthGuard} from "./services/auth.guard";

export const routes: Routes = [
    { path: '', component: LoginComponent },
    { path: 'home', component: HomeComponent, canActivate: [AuthGuard] },
    { path: 'projects', component: ProjectsComponent, canActivate: [AuthGuard] },
    { path: 'projects/detail/:id', component: ProjectDetailComponent, canActivate: [AuthGuard] },
    { path: 'register', component: RegisterComponent },
    { path: 'sentences', component: SentenceListComponent, canActivate: [AuthGuard] },
    { path: 'sentences/detail/:id', component: SentenceDetailComponent, canActivate: [AuthGuard] },
    { path: 'reset-password', component: ResetPasswordComponent },
    { path: 'change-password', component: ChangePasswordComponent },
    { path: '**', redirectTo: '', pathMatch: 'full' }
  ];
