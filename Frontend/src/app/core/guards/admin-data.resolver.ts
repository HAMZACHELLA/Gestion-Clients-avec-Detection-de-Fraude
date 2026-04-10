import { inject } from '@angular/core';
import { ResolveFn } from '@angular/router';
import { catchError, forkJoin, map, of } from 'rxjs';
import { AnalyticsService } from '../services/analytics.service';
import { CustomerService } from '../services/customer.service';

export const adminDataResolver: ResolveFn<boolean> = () => {
  const analyticsService = inject(AnalyticsService);
  const customerService = inject(CustomerService);

  return forkJoin({
    customers: customerService.getCustomers(),
    analytics: analyticsService.getAnalytics()
  }).pipe(
    map(() => true),
    catchError(error => {
      console.error('Admin data preload failed:', error);
      return of(true);
    })
  );
};
