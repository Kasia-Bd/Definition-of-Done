import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BrowserModule } from '@angular/platform-browser';
import {HttpClientModule, HttpClient, HTTP_INTERCEPTORS} from '@angular/common/http';
import { AppComponent } from './app.component';
import { SentenceModuleModule } from './sentence-module/sentence-module.module';
import { ReactiveFormsModule } from '@angular/forms';
import { routes } from './app.routes';
import {RouterModule} from "@angular/router";
import { LoginModuleModule } from "./login-module/login-module.module";
import { HomeModuleModule } from "./home-module/home-module.module";
import {BrowserAnimationsModule} from "@angular/platform-browser/animations";
import {ProjectsModuleModule} from "./projects-module/projects-module.module";
import {MatTooltipModule} from "@angular/material/tooltip";
import 'hammerjs';

@NgModule({
  imports: [
    AppComponent,
    CommonModule,
    BrowserModule,
    LoginModuleModule,
    HomeModuleModule,
    BrowserAnimationsModule,
    HttpClientModule,
    SentenceModuleModule,
    ProjectsModuleModule,
    ReactiveFormsModule,
    MatTooltipModule,
    RouterModule.forRoot(routes, { useHash: true })
  ],
  providers: [HttpClientModule],
})
export class AppModule { }
