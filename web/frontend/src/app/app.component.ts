import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SentenceListComponent } from './sentence-module/sentence-list/sentence-list.component';
import {NavbarComponent} from "./home-module/navbar/navbar.component";

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, SentenceListComponent, NavbarComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'frontend';
}
