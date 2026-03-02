import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

// DTO matching your backend RecommendationResponse
export interface RecommendationResponse {
  id: number | null;
  content: string;
  generatedAt: string; // backend sends LocalDateTime as ISO string
}

@Injectable({
  providedIn: 'root'
})
export class RecommendationService {

  private baseUrl = environment.apiUrl + '/user';  // /api/user

  constructor(private http: HttpClient) {}

  /**
   * Generate a new recommendation (optional foodQuery)
   * GET /api/user/recommendation?foodQuery=...
   */
  generateRecommendation(foodQuery?: string): Observable<RecommendationResponse> {
    let params = new HttpParams();
    if (foodQuery && foodQuery.trim()) {
      params = params.set('foodQuery', foodQuery.trim());
    }

    return this.http.get<RecommendationResponse>(`${this.baseUrl}/recommendation`, { params });
  }

  /**
   * Get all past recommendations
   * GET /api/user/recommendations
   */
  getMyRecommendations(): Observable<RecommendationResponse[]> {
    return this.http.get<RecommendationResponse[]>(`${this.baseUrl}/recommendations`);
  }
}