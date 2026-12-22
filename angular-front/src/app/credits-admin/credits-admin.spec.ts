import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CreditsAdmin } from './credits-admin';

describe('CreditsAdmin', () => {
  let component: CreditsAdmin;
  let fixture: ComponentFixture<CreditsAdmin>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreditsAdmin],
    }).compileComponents();

    fixture = TestBed.createComponent(CreditsAdmin);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
