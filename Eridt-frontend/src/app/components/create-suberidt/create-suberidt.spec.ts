import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateSuberidt } from './create-suberidt';

describe('CreateSuberidt', () => {
  let component: CreateSuberidt;
  let fixture: ComponentFixture<CreateSuberidt>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateSuberidt],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateSuberidt);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
