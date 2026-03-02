import { Injectable } from '@angular/core';
import { CanActivate, Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {

  constructor(private router: Router) {}

  canActivate(): boolean {
    // Temporary: always allow during dev
    return true;

    // Later when you want real guard:
    // if (localStorage.getItem('token')) {
    //   return true;
    // }
    // this.router.navigate(['/login']);
    // return false;
  }
}