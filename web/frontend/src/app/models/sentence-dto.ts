import { Part } from './part';

export interface SentenceDto {
  sentenceId: number,
  content: string,
  parts: Array<Part>
  }
