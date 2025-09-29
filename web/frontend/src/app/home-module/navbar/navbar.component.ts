import { Component, OnInit } from '@angular/core';
import { Router, NavigationEnd } from "@angular/router";
import {NgClass, NgForOf, NgIf} from "@angular/common";
import { ActiveProjectService } from "../../services/active-project.service";
import { UserService } from "../../services/user.service";
import { ActiveProjectDTO } from "../../models/active-project-dto";
import { CookieService } from "ngx-cookie-service";
import { isPlatformBrowser } from '@angular/common';
import {filter} from "rxjs";
import {switchMap} from "rxjs/operators";
import { timer } from 'rxjs';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [
    NgIf,
    NgClass
  ],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent {

  showDropdown = false;
  projects: { name: string; selected: boolean }[] = [];
  userId: number | null = null;
  activeProject: string = '';
  currentRoute: string = '';
  idCurrentDoDList: string | null = null;
  currentRoute2: string = '';

  constructor(
    private router: Router,
    private activeProjectService: ActiveProjectService,
    private userService: UserService,
    private cookieService: CookieService
  ) {
      this.router.events.pipe(
        filter(event => event instanceof NavigationEnd)
      ).subscribe((event: any) => {
        const url = event.urlAfterRedirects.split('/')[1];
        this.currentRoute2 = url;
      });

  }

  navigateToDoD() {
    let activeProject = this.activeProjectService.getActiveProject()
    // @ts-ignore
    this.activeProjectService.findActiveProjectById(+activeProject?.id)
      .subscribe({
        next: (activeProject: ActiveProjectDTO) => {
          this.idCurrentDoDList = activeProject.activeProjectId.toString();
          this.router.navigate(["projects/detail/", this.idCurrentDoDList]);
          // Any additional UI update logic can be triggered here.
        },
        error: (err) => {
          console.error(err);
        }
      });

  }

  isLoginPage(): boolean {
    this.currentRoute = window?.location.pathname;
    return this.currentRoute === '/' || this.currentRoute === '/reset-password' || this.currentRoute === '/register';
  }

  isProjectsPage(): boolean {
    this.currentRoute = window?.location.pathname;
    return this.currentRoute === "/projects";
  }

  navigateTo(page: string): void {
    this.router.navigate([`/${page}`]);
  }


  logOut(){
    this.cookieService.delete("token");
    this.projects = [];
    this.router.navigate([``])
  }

  settings(){
  }

}
