import { Component, OnInit} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NgIf, NgFor } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

import { SignupRequest } from '../../models/signup-request';
import { MessageResponse } from '../../models/message-response';
import {MatTooltipModule} from "@angular/material/tooltip";
import {MatButtonModule} from "@angular/material/button";


@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ CommonModule, FormsModule, MatTooltipModule, MatButtonModule],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {

  registerRequest: SignupRequest = {username: '', role: ["user"], password: ''}
  errorMsg: Array<string> = [];

  constructor(
    private router: Router,
    private authService: AuthService
    ){}


    register(){
      this.errorMsg = [];
      this.authService.registerUser(this.registerRequest).subscribe((response: MessageResponse) => {
        if(response?.error){
          alert(response?.error);
        } else {
          this.router.navigate(['login']);
        }
      })

      }


    login(){
      this.router.navigate(['login']);
      }
}
