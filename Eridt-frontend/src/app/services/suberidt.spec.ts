import { TestBed } from '@angular/core/testing';

import { Suberidt } from './suberidt';

describe('Suberidt', () => {
  let service: Suberidt;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Suberidt);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
