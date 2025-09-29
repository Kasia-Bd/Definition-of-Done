import {Component, OnInit, ViewEncapsulation} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NgIf, NgFor } from '@angular/common';
import {Router, RouterLink} from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { JwtResponse } from '../../models/jwt-response';
import { LoginRequest } from '../../models/login-request';
import {CookieService} from "ngx-cookie-service";

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [NgIf, NgFor, CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css',
  encapsulation: ViewEncapsulation.None,
})
export class LoginComponent implements OnInit {

    loginRequest: LoginRequest = {username: '', password: ''}
    errorMsg: Array<string> = [];

    constructor(
      private router: Router,
      private authService: AuthService,
      private cookieService: CookieService
      ){}

    ngOnInit(){

      }

    login(){
      this.errorMsg = [];
      this.authService.authenticateUser(this.loginRequest).subscribe({
        next: (res: JwtResponse) => {
          this.cookieService.set("token", res.token);
          this.router.navigate(['projects']);
          }
        })
      }

    register(){
      this.router.navigate(['register'])
      }

}
