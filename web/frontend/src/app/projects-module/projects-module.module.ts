import { NgModule, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule } from '@angular/common';
import {AppComponent} from "../app.component";
import {ProjectsComponent} from "./projects/projects.component";
import {ProjectDetailComponent} from "./project-detail/project-detail.component";
import {SentenceModuleModule} from "../sentence-module/sentence-module.module";
import {SentenceDetailComponent} from "../sentence-module/sentence-detail/sentence-detail.component";



@NgModule({
  declarations: [],
  imports: [
    AppComponent,
    CommonModule,
    SentenceModuleModule,
    ProjectsComponent,
    ProjectDetailComponent,
    SentenceDetailComponent,
    ProjectDetailComponent
  ],
  exports: [
    ProjectsComponent,
    ProjectDetailComponent
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class ProjectsModuleModule { }
