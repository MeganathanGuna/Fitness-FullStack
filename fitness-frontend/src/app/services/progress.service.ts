import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ProgressService {

  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  logWeight(logData: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/progress/weight-log`, logData, { withCredentials: true });
  }

  getSummary(period: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/progress/summary?period=${period}`, { withCredentials: true });
  }

  getChartData(type: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/progress/charts?type=${type}`, { withCredentials: true });
  }
}