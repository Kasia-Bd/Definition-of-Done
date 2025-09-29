import { Injectable } from '@angular/core';
import { CookieService } from 'ngx-cookie-service';
import { jwtDecode } from 'jwt-decode';
import { environment } from '../../environments/environment.prod';
import { catchError, map, switchMap } from 'rxjs/operators';
import { HttpClient } from '@angular/common/http';
import { ErrorHandlingService } from './error-handling.service';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { ResetRequest } from "../models/reset-request";
import { GenericResponse } from "../models/generic-response";
import { ChangePasswordRequest } from "../models/change-password-request";
import { ValidateTokenResponse } from "./validate-token-response";

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private apiUrl = environment.apiUrlUsers;
  public userEmailState$: BehaviorSubject<string> = new BehaviorSubject<string>("");
  public userEmail$ : Observable<string> = this.userEmailState$.asObservable();

  constructor(
    private cookieService: CookieService,
    private http: HttpClient,
    private errorHandlingService: ErrorHandlingService
  ) {}


  isLoggedIn(): boolean {
    const token = this.cookieService.get('token');
    return !!token;
  }

  getUserId(): Observable<number | null> {
    const token = this.cookieService.get('token');
    if (!token) {
      console.error('Token not found.');
      return of(null);
    }

    try {
      const decodedToken: any = jwtDecode(token);
      const username = decodedToken.sub;

      if (!username) {
        console.error('Username not found in token.');
        return of(null);
      }

      return this.getUserIdByUsername(username).pipe(
        map((idUser: number) => {
          return idUser;
        }),
        catchError((err) => {
          console.error('Error fetching user ID:', err);
          return of(null);
        })
      );

    } catch (error) {
      console.error('Error decoding token:', error);
      return of(null);
    }
  }

  getUserIdByUsername(username: string): Observable<number> {
    const url = `${this.apiUrl}/getIdUser/${username}`;
    return this.http.get<number>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  resetPassword(resetRequest: ResetRequest){
    const url = `${this.apiUrl}/resetPassword`;
    return this.http.post<GenericResponse>(url, {email: resetRequest.email}).pipe(catchError(this.errorHandlingService.handleError));
  }

  validateToken(token: string){
    const url = `${this.apiUrl}/validateToken`;
    return this.http.post<ValidateTokenResponse>(url, {token}).pipe(catchError(this.errorHandlingService.handleError));
  }

  changePassword(changePasswordRequest: ChangePasswordRequest){
    const url = `${this.apiUrl}/changePassword`;
    return this.http.post<GenericResponse>(url, changePasswordRequest).pipe(catchError(this.errorHandlingService.handleError));
  }

}
