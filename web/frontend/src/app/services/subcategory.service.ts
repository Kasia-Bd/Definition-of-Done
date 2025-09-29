import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment.prod";
import {HttpClient} from "@angular/common/http";
import {ErrorHandlingService} from "./error-handling.service";
import {SubCategoryDto} from "../models/subcategory-dto";
import {catchError} from "rxjs/operators";

@Injectable({
  providedIn: 'root'
})
export class SubcategoryService {
  private apiUrl = environment.apiUrlSubCategories;
  constructor(
    private http: HttpClient,
    private errorHandlingService: ErrorHandlingService
  ) { }

  getSubCategoriesForCategory(categoryName: string){
    const url = `${this.apiUrl}/getForCategory/${categoryName}`;
    return this.http.get<SubCategoryDto[]>(url).pipe(catchError(this.errorHandlingService.handleError));
  }


}
