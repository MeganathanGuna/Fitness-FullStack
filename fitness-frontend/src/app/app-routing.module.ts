import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './components/auth/login/login.component';
import { RegisterComponent } from './components/auth/register/register.component';
import { ProfileComponent } from './components/profile/profile.component';
import { WorkoutLogComponent } from './components/workout-log/workout-log.component';
import { NutritionLogComponent } from './components/nutrition-log/nutrition-log.component';
import { RecommendationsComponent } from './components/recommendations/recommendations.component';
import { ProgressComponent } from './components/progress/progress.component';
import { AuthGuard } from './guards/auth.guard';
import { DashboardLayoutComponent } from './layouts/dashboard-layout/dashboard-layout.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  {
    path: 'dashboard',
    component: DashboardLayoutComponent,
    children: [
      { path: '', redirectTo: 'profile', pathMatch: 'full' },
      { path: 'profile', component: ProfileComponent },
      { path: 'log-workout', component: WorkoutLogComponent },
      { path: 'log-nutrition', component: NutritionLogComponent },
      { path: 'recommendations', component: RecommendationsComponent },
      { path: 'progress', component: ProgressComponent }
    ]
  },

  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }