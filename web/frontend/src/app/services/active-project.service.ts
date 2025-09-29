import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment.prod";
import {ErrorHandlingService} from "./error-handling.service";
import {HttpClient} from "@angular/common/http";
import {catchError} from "rxjs/operators";
import {ActiveProject} from "../models/active-project";
import {ActiveProjectDTO} from "../models/active-project-dto";
import {BehaviorSubject, Observable, tap, throwError} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class ActiveProjectService {
  private apiUrl = environment.apiUrlActiveProjects;
  private activeProjectSubject = new BehaviorSubject<{
    name: string, id: string } | null>(null);
  activeProject$ = this.activeProjectSubject.asObservable(); // Observable for components to subscribe

  constructor(
    private http: HttpClient,
    private errorHandlingService: ErrorHandlingService
  ) { }


  setActiveProject(activeProject: {name: string, id: string } | null) {
    this.activeProjectSubject.next(activeProject);
  }

  getActiveProject(): {name: string, id: string } | null {
    return this.activeProjectSubject.value;
  }

  getAllProjectsForAUser(userId: number | null){
    const url = `${this.apiUrl}/getAllByUserId/${userId}`;
    return this.http.get<ActiveProjectDTO[]>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  findActiveProjectById(activeProjectId: number | undefined){
    const url = `${this.apiUrl}/getById/${activeProjectId}`;
    return this.http.get<ActiveProjectDTO>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  findActiveProjectByName(activeProjectName: string | null){
    const url = `${this.apiUrl}/getByName/${activeProjectName}`;
    return this.http.get<ActiveProjectDTO>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  findActiveProjectByNameAndUser(activeProjectName: string | null, userId: number){
    const url = `${this.apiUrl}/getByNameAndUser/${activeProjectName}/${userId}`;
    return this.http.get<ActiveProjectDTO>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  createActiveProject(activeProject: any, userId: number): Observable<ActiveProjectDTO> {

    const url = `${this.apiUrl}/add/${userId}`;

    return this.http.post<ActiveProjectDTO>(url, activeProject).pipe(
      tap(response => console.log("")),
      catchError(err => {
        console.error("Error occurred while calling the API:", err);
        return throwError(() => err);
      })
    );
  }

  copyActiveProject(activeProjectId: number, newName: string){
    const url = `${this.apiUrl}/copy/${activeProjectId}/${newName}`;
    return this.http.get<ActiveProjectDTO>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  deleteActiveProject(activeProjectId: number){
    const url = `${this.apiUrl}/delete/${activeProjectId}`;
    return this.http.delete<ActiveProjectDTO>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

}
