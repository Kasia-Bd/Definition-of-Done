import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment.prod';
import { ErrorHandlingService } from "./error-handling.service";
import { HttpClient } from "@angular/common/http";
import {catchError} from "rxjs/operators";
import {CategoryDto} from "../models/category-dto";

@Injectable({
  providedIn: 'root'
})
export class CategoryService {
  private apiUrl = environment.apiUrlCategories;

  constructor(
    private http: HttpClient,
    private errorHandlingService: ErrorHandlingService
  ) { }

  getAllCategories(){
    const url = `${this.apiUrl}/all`;
    return this.http.get<CategoryDto[]>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  findLikeByCategoryName(categoryName: string){
    const url = `${this.apiUrl}/getByLikeName/${categoryName}`;
    return this.http.get<CategoryDto[]>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

}
