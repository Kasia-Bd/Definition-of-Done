export interface Part {
  bracketType: string,
  openingIndex: number,
  closingIndex: number,
  text: string,
  optional: boolean,
  partsNested: Part[]
  }
