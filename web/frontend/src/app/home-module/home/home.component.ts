import {Component, OnInit, ViewChild} from '@angular/core';
import {CommonModule, NgFor, NgForOf, NgIf} from "@angular/common";
import {SentenceDetailComponent} from "../../sentence-module/sentence-detail/sentence-detail.component";
import {SentenceDto} from "../../models/sentence-dto";
import {SentenceService} from "../../services/sentence.service";
import {Router} from "@angular/router";
import {FormsModule} from "@angular/forms";
import {CategoryService} from "../../services/category.service";
import {CategoryDto} from "../../models/category-dto";
import {SubCategoryDto} from "../../models/subcategory-dto";
import {SubcategoryService} from "../../services/subcategory.service";
import {debounceTime, switchMap} from "rxjs/operators";
import {Subject} from "rxjs";
import {ActiveProjectDTO} from "../../models/active-project-dto";
import {SentenceChosenDTO} from "../../models/sentence-chosen-dto";
import {ActiveProjectService} from "../../services/active-project.service";
import {SentenceChosenService} from "../../services/sentence-chosen.service";
import {UserService} from "../../services/user.service";

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    NgForOf,
    SentenceDetailComponent,
    NgFor,
    NgIf,
    CommonModule,
    FormsModule
  ],
  providers: [
    SentenceService,
    CategoryService,
    SubcategoryService
  ],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent implements OnInit {
  sentences: SentenceDto[] = [];
  sentencesForSubcategory: SentenceDto[] = [];
  categories: CategoryDto[] = [];
  private searchSubject = new Subject<string>();
  selectedOption: string = 'category';
  isSidebarOpen: boolean = false;

  projectId: number = -1;
  activeProjectName: {name: string, id: string } | null = null;
  activeProject: ActiveProjectDTO | null = null;
  sentenceChosenList: SentenceChosenDTO[] = [];

  sentenceChosen: SentenceChosenDTO | null = null;
  isEditMode: boolean = false;
  mySentenceId: number | undefined = -1;
  sentenceCurrEdit: SentenceDto | null = null;
  @ViewChild(SentenceDetailComponent) sentenceDetailComponent: SentenceDetailComponent | undefined;
  filteredCategories: CategoryDto[] = [];
  currUserId: number = -1;
  selectedSubcategory: string | null = null;
  placeholderInputText: string = "Edit this to enter your custom DoD item";
  inputTextWithoutTemplate: string | null = null;

  constructor(private sentenceService: SentenceService,
              private categoryService: CategoryService,
              private subCategoryService: SubcategoryService,
              private userService: UserService,
              private activeProjectService: ActiveProjectService,
              private sentenceChosenService: SentenceChosenService,
              private router: Router){

    this.searchSubject.pipe(
      debounceTime(500),
    ).subscribe({
      next: (name: string) => {
        if (!name){
          this.filteredCategories = this.categories;
        } else {
          if (this.selectedOption === 'category'){
            this.filteredCategories = this.categories.filter(category => category.categoryName.includes(name));
          }
          if (this.selectedOption === 'subcategory'){
            this.filteredCategories = this.categories.filter(category => category.subcategories.some(
              subcategory => subcategory.subCategoryName.includes(name)));
            this.filteredCategories = this.filteredCategories.map(category => ({
              ...category,
              isActive: true,
              subcategories: category.subcategories.filter(subcategory => subcategory.subCategoryName.includes(name))
            }));
          }
        }
      },
      error: (err) => console.log(err)
    });
  }

  ngOnInit(){
    this.userService.getUserId().subscribe((userId: number | null) => {
      if (userId !== null) {
        this.currUserId = userId;
      }
    });
    this.activeProjectName = this.activeProjectService.getActiveProject();
    this.loadCategories();
  }

  onSearchInput(event: any): void {
    const categoryName = event.target.value;
    this.searchSubject.next(categoryName); // Emit the new value to the subject
  }

  loadSentencesForSubcategory(subCategoryName: string){
    this.selectedSubcategory = subCategoryName;
    this.sentenceService.getBySubCategory(subCategoryName).subscribe({
      next: (data: SentenceDto[]) => {
        this.sentencesForSubcategory = data;
      },
      error: err => console.log(err)
    })
  }

  loadCategories(){
    this.categoryService.getAllCategories().subscribe({
      next :(data: CategoryDto[]) => {
        this.categories = data;
        this.filteredCategories = data;
      },
      error: err => console.log(err)
    })
  }

  toggleSublist(categoryName: string){
    this.filteredCategories = this.filteredCategories.map(category => ({
      ...category,
      isActive: !category.isActive && categoryName === category.categoryName
    }))
  }


  toggleSideBar(){
    this.isSidebarOpen = !this.isSidebarOpen;
    this.loadSentences()
  }

  loadSentences(){
    this.activeProjectName = this.activeProjectService.getActiveProject();
    this.activeProjectService.findActiveProjectByNameAndUser(this.activeProjectName!.name, this.currUserId).subscribe({
      next: (activeProject: ActiveProjectDTO) => {
        this.activeProject = activeProject;
        this.projectId = this.activeProject.activeProjectId;

        if (this.projectId !== -1) {
          this.sentenceChosenService.getAllSentenceChosenByProjectId(this.projectId).subscribe({
            next: (sentenceChosenList: SentenceChosenDTO[]) => {
              this.sentenceChosenList = sentenceChosenList;
            },
            error: err => console.log(err)
          })
        }

      },
      error: (err) => console.log(err)
    })
  }


  onClickEdit(idSentenceChosen: number){
    if (this.isEditMode === false){
      this.sentenceChosenService.getSentenceChosen(idSentenceChosen).subscribe({
        next: (sentenceChosen: SentenceChosenDTO) => {
          this.sentenceChosen = sentenceChosen;

          if(this.sentenceDetailComponent){
            console.log("Calling onInitializationEdit with jsonContent ...")

          } else {
            console.error("sentenceDetailComponent is not yet available")
          }

          if (sentenceChosen.sentenceId != null){
            this.sentenceService.getSentence(sentenceChosen.sentenceId).subscribe({
              next: (sentence: SentenceDto) => {
                this.sentenceCurrEdit = sentence;
              },
              error: (err) => console.log(err)
            })
          } else {
            alert("Edit is not possible. Delete and add again with new version.")
          }

          this.mySentenceId = this.sentenceChosen?.sentenceId;
          this.isEditMode = true;

          this.activeProjectService.setActiveProject(this.activeProjectName);

        }, error: (err) => console.log(err)
      })
    } else {
      this.mySentenceId = -1;
      this.isEditMode = false;
    }
  }

  onClickDelete(idSentenceChosen: number){
    this.sentenceChosenService.deleteSentenceChosen(idSentenceChosen).subscribe({
      next: () => {
        alert("Successfully deleted!")
        this.activeProjectService.setActiveProject(this.activeProjectName);
      }, error: (err) => console.log(err)
    })
  }

  onEditCompleted() {
    this.loadSentences();  // refresh the list of sentence items
    this.isEditMode = false;  // exit edit mode
  }

  addSentenceToProjectWithoutTemplate(){
    this.activeProjectName = this.activeProjectService.getActiveProject();

    if (this.activeProjectName !== null){
      this.activeProjectService.findActiveProjectByNameAndUser(this.activeProjectName.name, this.currUserId).subscribe({
        next: (activeProject: ActiveProjectDTO) => {
          this.activeProject = activeProject;

          const sentenceChosen = {
            content: this.inputTextWithoutTemplate,
            activeProject: this.activeProject,
            jsonContent: "",
            sentence: null
          }
          this.sentenceChosenService.createSentenceChosenWithoutTemplate(sentenceChosen).subscribe({
            next: (sentenceC: SentenceChosenDTO) => {
              alert("Success adding sentence to active project without template");
            }, error: err => console.log(err)
          })

        }, error: (err: any) => console.log(err)
      })

    } else {
      alert("Choose active project!");
    }

  }

}
