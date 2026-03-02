import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

// DTO interfaces matching backend
export interface NutritionLogRequest {
  mealType: string;
  calories: number;
  proteinGrams?: number;
  fatGrams?: number;
  carbsGrams?: number;
  logDate?: string;     // ISO date string or empty
  notes?: string;
}

export interface NutritionLogResponse {
  id: number;
  mealType: string;
  calories: number;
  proteinGrams?: number;
  fatGrams?: number;
  carbsGrams?: number;
  logDate: string;
  notes?: string;
}

@Injectable({
  providedIn: 'root'
})
export class NutritionService {

  private baseUrl = environment.apiUrl + '/nutrition';  // /api/nutrition

  constructor(private http: HttpClient) {}

  /**
   * Log a new nutrition entry
   * POST /api/nutrition/log
   */
  createNutritionLog(logData: NutritionLogRequest): Observable<NutritionLogResponse> {
    return this.http.post<NutritionLogResponse>(`${this.baseUrl}/log`, logData);
  }

  /**
   * Get all nutrition logs
   * GET /api/nutrition/logs
   */
  getMyNutritionLogs(): Observable<NutritionLogResponse[]> {
    return this.http.get<NutritionLogResponse[]>(`${this.baseUrl}/logs`);
  }

  // Optional: future methods (add when needed)
  // getNutritionLogById(id: number): Observable<NutritionLogResponse> {
  //   return this.http.get<NutritionLogResponse>(`${this.baseUrl}/log/${id}`);
  // }

  // deleteNutritionLog(id: number): Observable<void> {
  //   return this.http.delete<void>(`${this.baseUrl}/log/${id}`);
  // }
}