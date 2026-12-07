import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NextActions } from './next-actions';

describe('NextActions', () => {
  let component: NextActions;
  let fixture: ComponentFixture<NextActions>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NextActions],
    }).compileComponents();

    fixture = TestBed.createComponent(NextActions);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
