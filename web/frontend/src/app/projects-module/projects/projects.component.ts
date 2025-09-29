import {Component, OnInit} from '@angular/core';
import {ActiveProject} from "../../models/active-project";
import {ActiveProjectService} from "../../services/active-project.service";
import {UserService} from "../../services/user.service";
import {NgForOf} from "@angular/common";
import {FormsModule} from "@angular/forms";
import {ActiveProjectDTO} from "../../models/active-project-dto";
import {Router} from "@angular/router";

@Component({
  selector: 'app-projects',
  standalone: true,
  imports: [
    NgForOf,
    FormsModule
  ],
  templateUrl: './projects.component.html',
  styleUrl: './projects.component.css'
})
export class ProjectsComponent implements OnInit {
  activeProjects: ActiveProjectDTO[] = [];
  userId: number | null = null;
  newProjectName: string = '';

  constructor(
    private activeProjectService: ActiveProjectService,
    private userService: UserService,
    private router: Router
  ){}

  ngOnInit(){
    this.userService.getUserId().subscribe({
      next: (idUser) => {
        if (idUser !== null) {
          this.userId = idUser;
          this.loadActiveProjects();
        } else {
          console.error('User ID is null, waiting...');
        }
      },
      error: (err) => console.error('Error getting user ID:', err)
    });
  }


  loadActiveProjects(){
    if (this.userId === null) {
      console.error("User ID is missing");
      return;
    }

    this.activeProjectService.getAllProjectsForAUser(this.userId).subscribe({
      next: (data: ActiveProjectDTO[]) => {
        this.activeProjects = data.reverse();
      }, error: err => console.log(err)
    })
  }

  navigateTo(activeProjectId: number){
    this.router.navigate(['projects/detail/', activeProjectId])
  }


  addProject(){
    if (!this.newProjectName.trim()) {
      console.error("Project name is required.");
      alert("Project name cannot be empty!");
      return;
    }

    if (!this.userId) {
      console.error("Cannot create project.");
      alert("User ID is required to create a project.");
      return;
    }

    const activeProject = {
      activeProjectName: this.newProjectName.trim(),
      sentencesChosen: []
    }

    this.activeProjectService.createActiveProject(activeProject, this.userId).subscribe({
      next: (project: ActiveProjectDTO) => {
        console.log("Success");
        window.location.reload();
      }, error: (err) => {
        console.log(err);
        alert("Failed to create project. Please try again.");
      }
    })
    this.newProjectName = 'New project';

  }

 onClickDelete(event: MouseEvent, activeProjectId: number){

    this.activeProjectService.deleteActiveProject(activeProjectId).subscribe({
      next: (activeProjectDto: ActiveProjectDTO) => {
        alert("Successfully deleted project");
      }, error: (err) => {
        console.log(err);
        alert("Failed to delete project. Please try again.");
      }
    })
 }

 onClickCopy(event: MouseEvent, activeProjectId: number){
    event.stopPropagation();
    const newName = prompt("Enter new project name: ")
    if (newName){
      this.activeProjectService.copyActiveProject(activeProjectId, newName).subscribe({
        next: (activeProjectDto: ActiveProjectDTO) => {
          alert("Successfully copied project");
          window.location.reload();
        },
        error: (err: any) => {
          console.log(err);
          alert("Failed to copy project. Please try again.")
        }
      })
    } else {
      alert("Project name cannot be empty.")
    }

 }

}
