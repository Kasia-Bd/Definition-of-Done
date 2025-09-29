import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { SentenceListComponent } from './sentence-list/sentence-list.component';
import { SentenceDetailComponent } from './sentence-detail/sentence-detail.component';
import { AppComponent } from "../app.component";

@NgModule({
  declarations: [
    ],
  imports: [
    AppComponent,
    CommonModule,
    HttpClientModule,
    SentenceListComponent,
    SentenceDetailComponent
    ],
  exports: [
    SentenceListComponent,
    SentenceDetailComponent
    ]
  })
export class SentenceModuleModule { }
