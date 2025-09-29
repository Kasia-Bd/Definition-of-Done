import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgFor, NgIf } from '@angular/common';
import { SentenceDto } from '../../models/sentence-dto';
import { SentenceService } from '../../services/sentence.service';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SentenceDetailComponent } from '../sentence-detail/sentence-detail.component'

@Component({
  selector: 'app-sentence-list',
  standalone: true,
  providers: [ SentenceService ],
  imports: [ NgFor, NgIf, CommonModule, FormsModule, SentenceDetailComponent ],
  templateUrl: './sentence-list.component.html',
  styleUrls: ['./sentence-list.component.css']
})
export class SentenceListComponent implements OnInit {
    sentences: SentenceDto[] = [];

    constructor(private service: SentenceService, private router: Router){}

    ngOnInit(){
      this.loadSentences();
    }

    loadSentences(){
      this.service.getAllSentences().subscribe({
        next: (data: SentenceDto[]) => {
          this.sentences = data;
          console.log(data);
          },
        error: err => console.log(err)
        })
      }

}
