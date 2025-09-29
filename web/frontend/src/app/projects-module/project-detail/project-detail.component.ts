import {AfterViewChecked, ChangeDetectorRef, Component, OnInit, ViewChild, AfterViewInit } from '@angular/core';
import {ActiveProject} from "../../models/active-project";
import {ActiveProjectService} from "../../services/active-project.service";
import {ActivatedRoute, Router} from "@angular/router";
import {SentenceChosenService} from "../../services/sentence-chosen.service";
import {SentenceChosen} from "../../models/sentence-chosen";
import {CommonModule, NgFor, NgForOf, NgIf} from "@angular/common";
import {SentenceChosenDTO} from "../../models/sentence-chosen-dto";
import {SentenceDetailComponent} from "../../sentence-module/sentence-detail/sentence-detail.component";
import {SentenceDto} from "../../models/sentence-dto";
import {SentenceService} from "../../services/sentence.service";
import {ActiveProjectDTO} from "../../models/active-project-dto";
import {UserService} from "../../services/user.service";

@Component({
  selector: 'app-project-detail',
  standalone: true,
  imports: [
    NgForOf, NgFor, NgIf, CommonModule, SentenceDetailComponent
  ],
  templateUrl: './project-detail.component.html',
  styleUrl: './project-detail.component.css'
})
export class ProjectDetailComponent implements OnInit {
    @ViewChild(SentenceDetailComponent) sentenceDetailComponent: SentenceDetailComponent | undefined;
    projectId: number | null = null;
    projectName: string | undefined = '';
    sentenceChosenList: SentenceChosenDTO[] = [];
    sentenceChosen: SentenceChosenDTO | null = null;
    isEditMode: boolean = false;
    mySentenceId: number | undefined = -1;
    sentenceCurrEdit: SentenceDto | null = null;
    showSaveConfirmation: boolean = false;
    isAutomaticSaveMode: boolean = false;
    previewSentenceBegin: string | undefined = '';

  constructor(
      private cd: ChangeDetectorRef,
      private activeProjectService: ActiveProjectService,
      private sentenceChosenService: SentenceChosenService,
      private sentenceService: SentenceService,
      private userService: UserService,
      private route: ActivatedRoute,
      private router: Router
    ){}



    ngOnInit(){
      this.route.params.subscribe((params) => {

        const id = params['id'];
        this.projectId = parseInt(id, 10);
        this.cd.detectChanges();

        if (this.projectId){
          this.activeProjectService.findActiveProjectById(this.projectId).subscribe({
            next: (project: ActiveProjectDTO) => {
              this.projectName = project?.activeProjectName;
              // @ts-ignore
              this.activeProjectService.setActiveProject({name: project?.activeProjectName, id: this.projectId});
            },
            error: (err: any) => console.log(err)
          })
        }
        this.loadSentences();

      });

    }

    loadSentences(){
      this.sentenceChosenService.getAllSentenceChosenByProjectId(this.projectId).subscribe({
        next: (sentenceChosenList: SentenceChosenDTO[])=> {
          this.sentenceChosenList = sentenceChosenList;
        },
        error: err => console.log(err)
      })
    }

  onClickNavigateToCatalog(){
    this.router.navigate(['home/'])
  }

  onClickEdit(idSentenceChosen: number | undefined){
      if (!this.isEditMode && !this.isAutomaticSaveMode){

        this.sentenceChosenService.getSentenceChosen(idSentenceChosen).subscribe({
          next: (sentenceChosen: SentenceChosenDTO) => {
            this.sentenceChosen = sentenceChosen;

            if(this.sentenceDetailComponent){

              console.log("Calling onInitializationEdit with jsonContent ...")

            } else {
              console.error("sentenceDetailComponent is not yet available")
            }

            this.sentenceService.getSentence(sentenceChosen.sentenceId).subscribe({
              next: (sentence: SentenceDto) => {
                this.sentenceCurrEdit = sentence;
                this.previewSentenceBegin = this.sentenceDetailComponent?.getPreviewSentence();
              },
              error: (err) => console.log(err)
            })
            this.mySentenceId = this.sentenceChosen?.sentenceId;
            this.isEditMode = true;
          }, error: (err) => console.log(err)
        })
      } else if (this.isEditMode && (this.sentenceDetailComponent?.getPreviewSentence() !== this.previewSentenceBegin)){
        this.showSaveConfirmation = true;
      } else {
        this.mySentenceId = -1;
        this.isEditMode = false;
      }
    }

  confirmSave(){
    this.sentenceDetailComponent?.updateSentence();
  }

  cancelSave(){
    this.showSaveConfirmation = false;
  }

    onClickDelete(idSentenceChosen: number){
      this.sentenceChosenService.deleteSentenceChosen(idSentenceChosen).subscribe({
        next: () => {
          alert("Successfully deleted!")
          window.location.reload();
        }, error: (err) => console.log(err)
      })
    }

  onEditCompleted() {
    if (!this.showSaveConfirmation){
      alert("Successful edit");
    }
    this.loadSentences();
    this.showSaveConfirmation = false;
    this.isEditMode = false;
  }


}
