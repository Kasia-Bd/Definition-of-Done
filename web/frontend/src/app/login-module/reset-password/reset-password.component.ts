import {Component, ViewEncapsulation} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {Router, RouterLink} from "@angular/router";
import {GenericResponse} from "../../models/generic-response";
import {UserService} from "../../services/user.service";
import {NgIf} from "@angular/common";
import {ValidateTokenResponse} from "../../services/validate-token-response";

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [
    FormsModule,
    RouterLink,
    NgIf
  ],
  templateUrl: './reset-password.component.html',
  styleUrl: './reset-password.component.css',
  encapsulation: ViewEncapsulation.None,
})
export class ResetPasswordComponent {
    email: string = '';
    showResetPasswordView: boolean = false;
    token: string = '';

    constructor(
      private userService: UserService,
      private router: Router,
    ){}

    sendEmail(){
      this.userService.resetPassword({email: this.email}).subscribe({
        next: (genericResponse: GenericResponse) => {
        }, error: (err) => console.log(err)
      })
    }

  sendToken(){
      this.userService.validateToken(this.token).subscribe({
        next: (response: ValidateTokenResponse) => {
          console.log(response.message);
          this.email = response.email;
          this.userService.userEmailState$.next(this.email);
          this.router.navigate([`/change-password`]);
        },
        error: (err) => console.log(err)
      })
  }

  switchView(){
      this.showResetPasswordView = !this.showResetPasswordView;
  }
}
