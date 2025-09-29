import { TestBed } from '@angular/core/testing';

import { SentenceChosenService } from './sentence-chosen.service';

describe('SentenceChosenService', () => {
  let service: SentenceChosenService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SentenceChosenService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
