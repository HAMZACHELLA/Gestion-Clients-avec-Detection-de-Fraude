import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, forkJoin, map, shareReplay, tap, throwError } from 'rxjs';
import { AnalyticsData } from '../models';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  private apiUrl = `${environment.apiBaseUrl}/api/analytics/accounts`;
  private analyticsCache$?: Observable<AnalyticsData[]>;
  private analyticsCacheCreatedAt = 0;
  private analyticsSnapshot: AnalyticsData[] = [];
  private dashboardMetricsSnapshot: {
    totalChecked: number;
    fraudCount: number;
    passedCount: number;
    fraudRate: number;
  } | null = null;
  private readonly analyticsCacheTtlMs = 15000;

  constructor(private http: HttpClient) {}

  getAnalytics(): Observable<AnalyticsData[]> {
    const now = Date.now();
    const cacheIsExpired = now - this.analyticsCacheCreatedAt > this.analyticsCacheTtlMs;

    if (!this.analyticsCache$ || cacheIsExpired) {
      this.analyticsCache$ = forkJoin([
        this.http.get<Array<{ customerId: string; reasons: string[] }>>(`${this.apiUrl}/fraud`),
        this.http.get<Array<{ customerId: string; reasons: string[] }>>(`${this.apiUrl}/passed`)
      ]).pipe(
        map(([fraudAccounts, passedAccounts]) => {
          const fraudData: AnalyticsData[] = fraudAccounts.map(account => ({
            customerId: account.customerId,
            status: 'fraud',
            reasons: account.reasons || []
          }));

          const passedData: AnalyticsData[] = passedAccounts.map(account => ({
            customerId: account.customerId,
            status: 'passed',
            reasons: account.reasons || []
          }));

          return [...fraudData, ...passedData];
        }),
        tap(data => {
          this.analyticsSnapshot = data;
        }),
        catchError(error => {
          this.analyticsCache$ = undefined;
          return throwError(() => error);
        }),
        shareReplay(1)
      );
      this.analyticsCacheCreatedAt = now;
    }

    return this.analyticsCache$;
  }

  getCachedAnalytics(): AnalyticsData[] | null {
    return this.analyticsSnapshot.length > 0 ? this.analyticsSnapshot : null;
  }

  getCachedDashboardMetrics(): {
    totalChecked: number;
    fraudCount: number;
    passedCount: number;
    fraudRate: number;
  } | null {
    return this.dashboardMetricsSnapshot;
  }

  getDashboardMetrics(): Observable<{
    totalChecked: number;
    fraudCount: number;
    passedCount: number;
    fraudRate: number;
  }> {
    return this.getAnalytics().pipe(
      map(accounts => {
        const fraudCount = accounts.filter(account => account.status === 'fraud').length;
        const passedCount = accounts.filter(account => account.status === 'passed').length;
        const totalChecked = accounts.length;
        const fraudRate = totalChecked ? Math.round((fraudCount / totalChecked) * 100) : 0;

        return {
          totalChecked,
          fraudCount,
          passedCount,
          fraudRate
        };
      }),
      tap(metrics => {
        this.dashboardMetricsSnapshot = metrics;
      })
    );
  }
}
