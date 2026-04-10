import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AnalyticsService } from '../../../core/services/analytics.service';
import { CustomerService } from '../../../core/services/customer.service';
import { catchError, combineLatest, finalize, of, retry, take, timeout } from 'rxjs';
import { Customer } from '../../../core/models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  readonly skeletonCards = [1, 2, 3, 4];
  private readonly defaultAnalytics = {
    totalChecked: 0,
    fraudCount: 0,
    passedCount: 0,
    fraudRate: 0
  };

  metrics = {
    totalCustomers: 0,
    totalChecked: 0,
    fraudAccounts: 0,
    fraudRate: 0
  };
  
  loading = false;
  error: string | null = null;

  constructor(
    private analyticsService: AnalyticsService,
    private customerService: CustomerService
  ) {}

  ngOnInit() {
    this.seedFromCache();
    this.loadDashboardData();
  }

  loadDashboardData() {
    if (this.loading) {
      return;
    }

    this.loading = true;
    this.error = null;
    let customersFailed = false;
    let analyticsFailed = false;

    const customers$ = this.customerService.getCustomers().pipe(
        timeout(10000),
        retry({ count: 1, delay: 350 }),
        catchError(error => {
          customersFailed = true;
          console.error('Dashboard customers load failed:', error);
          return of([] as Customer[]);
        })
      );

    const analytics$ = this.analyticsService.getDashboardMetrics().pipe(
        timeout(10000),
        retry({ count: 1, delay: 350 }),
        catchError(error => {
          analyticsFailed = true;
          console.error('Dashboard analytics load failed:', error);
          return of(this.defaultAnalytics);
        })
      );

    combineLatest([customers$, analytics$]).pipe(
      take(1),
      finalize(() => {
        this.loading = false;
      })
    ).subscribe({
      next: ([customers, analytics]) => {
        this.metrics = {
          totalCustomers: customers.length,
          totalChecked: analytics.totalChecked,
          fraudAccounts: analytics.fraudCount,
          fraudRate: analytics.fraudRate
        };
        if (customersFailed && analyticsFailed) {
          this.error = 'Some services are slow right now. Showing fallback dashboard values.';
        } else if (customersFailed || analyticsFailed) {
          this.error = 'Dashboard loaded partially. Some cards may be delayed.';
        }
      }
    });
  }

  trackByIndex(index: number): number {
    return index;
  }

  private seedFromCache() {
    const cachedMetrics = this.analyticsService.getCachedDashboardMetrics();
    const cachedCustomers = this.customerService.getCachedCustomers();
    const cachedAnalytics = this.analyticsService.getCachedAnalytics();

    if (cachedMetrics || cachedCustomers || cachedAnalytics) {
      const totalCustomers = cachedCustomers ? cachedCustomers.length : this.metrics.totalCustomers;
      const totalChecked = cachedMetrics?.totalChecked ?? (cachedAnalytics ? cachedAnalytics.length : this.metrics.totalChecked);
      const fraudAccounts = cachedMetrics?.fraudCount ?? (cachedAnalytics ? cachedAnalytics.filter(account => account.status === 'fraud').length : this.metrics.fraudAccounts);
      const fraudRate = totalChecked ? Math.round((fraudAccounts / totalChecked) * 100) : 0;

      this.metrics = {
        totalCustomers,
        totalChecked,
        fraudAccounts,
        fraudRate
      };
    }
  }
}
