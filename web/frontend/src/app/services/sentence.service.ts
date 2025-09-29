import { Injectable } from '@angular/core';
import { HttpClientModule, HttpClient } from '@angular/common/http';
import { SentenceDto } from '../models/sentence-dto';
import { Observable } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment.prod';
import { ErrorHandlingService } from './error-handling.service';

@Injectable({
  providedIn: 'root'
})
export class SentenceService {
  private apiUrl = environment.apiUrlSentences;
  constructor(
    private http: HttpClient,
    private errorHandlingService: ErrorHandlingService
    ) { }

    getSentence(id: number): Observable<SentenceDto>{
      const url = `${this.apiUrl}/getById/${id}`;
      return this.http.get<SentenceDto>(url).pipe(catchError(this.errorHandlingService.handleError));
      }

    createSentence(sentence: SentenceDto): Observable<SentenceDto> {
      const url = `${this.apiUrl}/add`;
      return this.http.post<SentenceDto>(url, sentence).pipe(catchError(this.errorHandlingService.handleError));
      }

    deleteSentence(id: number): Observable<SentenceDto>{
      const url = `${this.apiUrl}/delete/${id}`;
      return this.http.delete<SentenceDto>(url).pipe(catchError(this.errorHandlingService.handleError));
     }

    getAllSentences(): Observable<SentenceDto[]>{
      const url = `${this.apiUrl}/all`;
      return this.http.get<SentenceDto[]>(url).pipe(catchError(this.errorHandlingService.handleError));
      }

    getBySubCategory(subCategoryName: string): Observable<SentenceDto[]>{
      const url = `${this.apiUrl}/getBySubCategory/${subCategoryName}`;
      return this.http.get<SentenceDto[]>(url).pipe(catchError(this.errorHandlingService.handleError));
      }

}
