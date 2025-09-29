import { Injectable } from '@angular/core';
import { PartEdited } from "../models/part-edited";

@Injectable({
  providedIn: 'root',
})
export class JsonParserService {
  editedParts: PartEdited[] = [];

  constructor() {}

  loadJson(jsonContent: string | undefined): PartEdited[] | null {
    try {
      this.editedParts = JSON.parse(jsonContent || '[]') as PartEdited[];
      return this.editedParts;
    } catch (error) {
      console.error('Error parsing JSON:', error);
      return null;
    }
  }

  getEditedParts(): PartEdited[] {
    return this.editedParts;
  }
}
