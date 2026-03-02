import { Component, OnInit } from '@angular/core';
import { RecommendationService } from 'src/app/services/recommendation.service';
import { MatSnackBar } from '@angular/material/snack-bar';

export interface RecommendationResponse {
  id: number | null;
  content: string;
  generatedAt: string;
}

@Component({
  selector: 'app-recommendations',
  templateUrl: './recommendations.component.html',
  styleUrls: ['./recommendations.component.scss']
})
export class RecommendationsComponent implements OnInit {

  recommendations: RecommendationResponse[] = [];
  isLoading = false;
  errorMessage: string | null = null;

  foodQuery: string = '';
  generatingNew = false;

  constructor(
    private recommendationService: RecommendationService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadRecommendations();
  }

  loadRecommendations(): void {
    this.isLoading = true;
    this.recommendationService.getMyRecommendations().subscribe({
      next: (data) => {
        console.log('BACKEND DATA:', JSON.stringify(data, null, 2));
        this.recommendations = data || [];
        this.isLoading = false;
      },
      error: (err) => {
        console.error('LOAD ERROR:', err);
        this.snackBar.open('Failed to load', 'Close', { duration: 4000 });
        this.isLoading = false;
      }
    });
  }

  generateNewRecommendation(): void {
    this.generatingNew = true;
    this.recommendationService.generateRecommendation(this.foodQuery.trim()).subscribe({
      next: (newRec) => {
        console.log('NEW REC:', JSON.stringify(newRec, null, 2));
        this.snackBar.open('Generated!', 'Close', { duration: 3000 });
        this.recommendations.unshift(newRec);
        this.foodQuery = '';
        this.generatingNew = false;
      },
      error: (err) => {
        console.error('GENERATE ERROR:', err);
        this.snackBar.open('Failed', 'Close', { duration: 4000 });
        this.generatingNew = false;
      }
    });
  }

  formatDate(isoDate: string): string {
    if (!isoDate) return 'Unknown';
    return new Date(isoDate).toLocaleString('en-IN', {
      day: 'numeric', month: 'long', year: 'numeric',
      hour: '2-digit', minute: '2-digit'
    });
  }
}