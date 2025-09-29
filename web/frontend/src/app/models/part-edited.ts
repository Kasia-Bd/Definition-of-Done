import { Part } from './part';

export interface PartEdited {
  bracketType: string,
  openingIndex: number,
  closingIndex: number,
  text: string,
  isOptional: boolean,
  partsNested: PartEdited[],

  options: PartEdited[],
  leftOptions: PartEdited[],
  selectedOptions: PartEdited[],
  selectedOption?: PartEdited | null,
  inputText: string,

  type: string,
  included: boolean,
  reverted: boolean
  }
