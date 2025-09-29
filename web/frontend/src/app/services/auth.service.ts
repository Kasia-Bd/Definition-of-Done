import { Injectable } from '@angular/core';
import { HttpClientModule, HttpClient } from '@angular/common/http';
import { catchError } from 'rxjs/operators';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment.prod';
import { ErrorHandlingService } from './error-handling.service';

import { LoginRequest } from '../models/login-request';
import { SignupRequest } from '../models/signup-request';
import { JwtResponse } from '../models/jwt-response';
import { MessageResponse } from '../models/message-response';
import {ResetRequest} from "../models/reset-request";
import {GenericResponse} from "../models/generic-response";

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl: string = environment.apiUrlAuth;
  constructor(
    private http: HttpClient,
    private errorHandlingService: ErrorHandlingService
    ) { }

    authenticateUser(loginRequest: LoginRequest){
      const url = `${this.apiUrl}/signin`;
      return this.http.post<JwtResponse>(url, loginRequest).pipe(catchError(this.errorHandlingService.handleError));
      }

    registerUser(signUpRequest: SignupRequest){
      const url = `${this.apiUrl}/signup`;
      return this.http.post<MessageResponse>(url, signUpRequest).pipe(catchError(this.errorHandlingService.handleError));
      }


}
