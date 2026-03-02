import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface WorkoutLogRequest {
  activityType: string;
  durationMinutes: number;
  caloriesBurned?: number;
  logDate?: string;     // ISO date string or empty
  notes?: string;
}

export interface WorkoutLogResponse {
  id: number;
  activityType: string;
  durationMinutes: number;
  caloriesBurned?: number;
  logDate: string;
  notes?: string;
}

@Injectable({
  providedIn: 'root'
})
export class WorkoutService {

  private apiUrl = environment.apiUrl + '/workout';  // /api/workout

  constructor(private http: HttpClient) {}

  /**
   * Log a new workout (POST /api/workout/log)
   */
  createLog(logData: WorkoutLogRequest): Observable<WorkoutLogResponse> {
    return this.http.post<WorkoutLogResponse>(`${this.apiUrl}/log`, logData);
  }

  /**
   * Get all workout logs (GET /api/workout/logs)
   */
  getMyLogs(): Observable<WorkoutLogResponse[]> {
    return this.http.get<WorkoutLogResponse[]>(`${this.apiUrl}/logs`);
  }

  // Optional: if you want to add delete later
  deleteLog(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/log/${id}`);
  }
}