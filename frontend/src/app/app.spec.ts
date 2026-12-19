import { TestBed } from '@angular/core/testing';

import { provideHttpClient } from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  afterEach,
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import { App } from './app';

describe('Claims Management App', () => {

  let httpTesting: HttpTestingController;

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [App],

      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]

    }).compileComponents();

    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should display the login page', () => {

    const fixture = TestBed.createComponent(App);

    fixture.detectChanges();

    expect(
      fixture.nativeElement.textContent
    ).toContain('Welcome back');
  });

  it('should log in and display claimant claims', () => {

    const fixture = TestBed.createComponent(App);

    fixture.detectChanges();

    const app = fixture.componentInstance;

    app.email = 'claimant@example.com';
    app.password = 'claimant-demo';

    app.login();

    const authRequest = httpTesting.expectOne('/api/auth/me');

    expect(authRequest.request.method).toBe('GET');

    expect(
      authRequest.request.headers.has('Authorization')
    ).toBe(true);

    authRequest.flush({
      email: 'claimant@example.com',
      role: 'CLAIMANT'
    });

    fixture.detectChanges();

    const claimsRequest =
      httpTesting.expectOne('/api/claims/my');

    claimsRequest.flush([]);

    fixture.detectChanges();

    expect(
      fixture.nativeElement.textContent
    ).toContain('My Claims');

    app.logout();

    fixture.detectChanges();

    expect(
      fixture.nativeElement.textContent
    ).toContain('Welcome back');
  });

  it('should display an error for invalid credentials', () => {

    const fixture = TestBed.createComponent(App);

    fixture.detectChanges();

    const app = fixture.componentInstance;

    app.email = 'claimant@example.com';
    app.password = 'incorrect-password';

    app.login();

    httpTesting.expectOne('/api/auth/me').flush(
      null,
      {
        status: 401,
        statusText: 'Unauthorized'
      }
    );

    fixture.detectChanges();

    expect(
      fixture.nativeElement.textContent
    ).toContain('Invalid email or password.');
  });
});