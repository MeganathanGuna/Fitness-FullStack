import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap, catchError } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = environment.apiUrl;
  private loggedIn = new BehaviorSubject<boolean>(localStorage.getItem('isLoggedIn') === 'true');
  isLoggedIn = this.loggedIn.asObservable();

  constructor(private http: HttpClient) {}

  register(userData: any): Observable<string> {
    return this.http.post(`${this.apiUrl}/auth/register`, userData, { responseType: 'text' });
  }

  login(loginData: any): Observable<string> {
    return this.http.post(`${this.apiUrl}/auth/login`, loginData, {
      responseType: 'text',          // ← IMPORTANT: expect plain text
      withCredentials: true
    }).pipe(
      tap((response: string) => {
        console.log('Login response:', response);  // debug
        localStorage.setItem('isLoggedIn', 'true');
        this.loggedIn.next(true);
      }),
      catchError(error => {
        console.error('Login error:', error);
        throw error;
      })
    );
  }

  logout(): void {
    this.http.post(`${this.apiUrl}/auth/logout`, {}, { withCredentials: true, responseType: 'text' }).subscribe();
    localStorage.removeItem('isLoggedIn');
    this.loggedIn.next(false);
  }

  isAuthenticated(): boolean {
    return this.loggedIn.value;
  }
}