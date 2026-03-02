import { Component, OnInit } from '@angular/core';
import { NutritionService } from 'src/app/services/nutrition.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-nutrition-log',
  templateUrl: './nutrition-log.component.html',
  styleUrls: ['./nutrition-log.component.scss']
})
export class NutritionLogComponent implements OnInit {

  // Form data
  nutrition = {
    mealType: '',
    calories: null as number | null,
    proteinGrams: null as number | null,
    fatGrams: null as number | null,
    carbsGrams: null as number | null,
    logDate: '',
    notes: ''
  };

  // List of logged nutrition entries
  nutritionLogs: any[] = [];

  // Loading & error states
  isLoading = false;
  errorMessage: string | null = null;

  constructor(
    private nutritionService: NutritionService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.loadNutritionLogs();
  }

  loadNutritionLogs(): void {
    this.isLoading = true;
    this.nutritionService.getMyNutritionLogs().subscribe({
      next: (data) => {
        this.nutritionLogs = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Failed to load nutrition logs', err);
        this.errorMessage = 'Could not load your nutrition logs';
        this.isLoading = false;
        this.snackBar.open('Failed to load nutrition logs', 'Close', { duration: 4000 });
      }
    });
  }

  onSubmit(): void {
    if (!this.nutrition.mealType || this.nutrition.calories === null) {
      this.snackBar.open('Please fill required fields', 'Close', { duration: 3000 });
      return;
    }

    this.isLoading = true;

    const payload = {
      mealType: this.nutrition.mealType,
      calories: this.nutrition.calories!,
      proteinGrams: this.nutrition.proteinGrams ?? undefined,
      fatGrams: this.nutrition.fatGrams ?? undefined,
      carbsGrams: this.nutrition.carbsGrams ?? undefined,
      logDate: this.nutrition.logDate || undefined,
      notes: this.nutrition.notes || undefined
    };

    this.nutritionService.createNutritionLog(payload).subscribe({
      next: (response) => {
        this.snackBar.open('Nutrition logged successfully!', 'Close', { duration: 3000 });
        this.resetForm();
        this.loadNutritionLogs(); // refresh list
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Failed to log nutrition', err);
        this.snackBar.open('Failed to log nutrition', 'Close', { duration: 4000 });
        this.isLoading = false;
      }
    });
  }

  resetForm(): void {
    this.nutrition = {
      mealType: '',
      calories: null,
      proteinGrams: null,
      fatGrams: null,
      carbsGrams: null,
      logDate: '',
      notes: ''
    };
  }

  formatDate(date: string): string {
    return new Date(date).toLocaleDateString('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric'
    });
  }
}