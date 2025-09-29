import {Component, Input, OnInit, ViewEncapsulation} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {UserService} from "../../services/user.service";
import {GenericResponse} from "../../models/generic-response";
import {ChangePasswordRequest} from "../../models/change-password-request";

@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [
    FormsModule,
    RouterLink
  ],
  templateUrl: './change-password.component.html',
  styleUrl: './change-password.component.css',
  encapsulation: ViewEncapsulation.None,
})
export class ChangePasswordComponent implements OnInit {
    email: string = '';
    password: string = '';
    confirmPassword: string = '';

    constructor(
      private userService: UserService,
      private router: Router
    ){}

  ngOnInit(){
    this.userService.userEmail$.subscribe((email) => {
      this.email = email;
    })
  }

    changePassword(){
      if (this.password !== this.confirmPassword){
        alert("Passwords are not the same");
        return;
      }

      if (this.email === ''){
        alert("Email is not retrieved from previous steps. Try again.")
        return;
      }

      const changePasswordRequest: ChangePasswordRequest = {
        email: this.email,
        password: this.password
      }

        this.userService.changePassword(changePasswordRequest).subscribe({
          next: (response: GenericResponse) => {
            console.log(response.message);
            this.password = '';
            this.confirmPassword = '';
            alert("Password changed successfully");
          },
          error: (err) => console.log(err)
        })
    }
}
