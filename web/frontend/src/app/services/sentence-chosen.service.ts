import { Injectable } from '@angular/core';
import {environment} from "../../environments/environment.prod";
import {ErrorHandlingService} from "./error-handling.service";
import {HttpClient} from "@angular/common/http";
import {SentenceChosen} from "../models/sentence-chosen";
import {Observable} from "rxjs";
import {catchError} from "rxjs/operators";
import {SentenceChosenDTO} from "../models/sentence-chosen-dto";

@Injectable({
  providedIn: 'root'
})
export class SentenceChosenService {

  private apiUrl = environment.apiUrlSentencesChosen;
  constructor(
    private http: HttpClient,
    private errorHandlingService: ErrorHandlingService
  ) { }


  getAllSentenceChosenByProjectId(projectId: number | null){
    const url = `${this.apiUrl}/getAllByProjectId/${projectId}`;
    return this.http.get<SentenceChosenDTO[]>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  getSentenceChosen(idSentenceChosen: number | undefined): Observable<SentenceChosenDTO>{
    const url = `${this.apiUrl}/getById/${idSentenceChosen}`;
    return this.http.get<SentenceChosenDTO>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  createSentenceChosen(sentenceChosen: any): Observable<SentenceChosenDTO>{
    const url = `${this.apiUrl}/add`;
    return this.http.post<SentenceChosenDTO>(url, sentenceChosen).pipe(catchError(this.errorHandlingService.handleError));
  }

  createSentenceChosenWithoutTemplate(sentenceChosen: any): Observable<SentenceChosenDTO>{
    const url = `${this.apiUrl}/addWithoutTemplate`;
    return this.http.post<SentenceChosenDTO>(url, sentenceChosen).pipe(catchError(this.errorHandlingService.handleError));
  }

  updateSentenceChosen(sentenceChosen: any): Observable<SentenceChosenDTO>{
    const url = `${this.apiUrl}/update`;
    return this.http.put<SentenceChosenDTO>(url, sentenceChosen).pipe(catchError(this.errorHandlingService.handleError));
  }

  deleteSentenceChosen(idSentenceChosen: number): Observable<SentenceChosenDTO> {
    const url = `${this.apiUrl}/delete/${idSentenceChosen}`;
    return this.http.delete<SentenceChosenDTO>(url).pipe(catchError(this.errorHandlingService.handleError));
  }

  getAllSentencesChosen(){
    const url = `${this.apiUrl}/all`;
    return this.http.get<SentenceChosenDTO[]>(url).pipe(catchError(this.errorHandlingService.handleError));
  }
}
