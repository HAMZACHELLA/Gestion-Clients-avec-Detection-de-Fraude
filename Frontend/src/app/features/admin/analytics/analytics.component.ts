import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { AnalyticsService } from '../../../core/services/analytics.service';
import { AnalyticsData } from '../../../core/models';
import { Subject, catchError, debounceTime, distinctUntilChanged, finalize, of, startWith, takeUntil, timeout } from 'rxjs';

@Component({
  selector: 'app-analytics',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './analytics.component.html'
})
export class AnalyticsComponent implements OnInit, OnDestroy {
  analyticsData: AnalyticsData[] = [];
  filteredAnalytics: AnalyticsData[] = [];
  visibleAnalytics: AnalyticsData[] = [];
  loading = false;
  error: string | null = null;
  searchControl = new FormControl('', { nonNullable: true });
  statusControl = new FormControl<'all' | 'fraud' | 'passed'>('all', { nonNullable: true });
  currentPage = 1;
  readonly pageSize = 25;
  totalPages = 1;
  summary = {
    totalChecked: 0,
    fraudCount: 0,
    passedCount: 0,
    fraudRate: 0
  };
  private readonly destroy$ = new Subject<void>();
  private analyticsSearchIndex: string[] = [];

  constructor(private analyticsService: AnalyticsService) {}

  ngOnInit() {
    const cachedAnalytics = this.analyticsService.getCachedAnalytics();
    if (cachedAnalytics?.length) {
      this.analyticsData = cachedAnalytics;
      this.buildSearchIndex();
      this.calculateSummary();
      this.applyFilter();
    } else {
      this.loadAnalytics();
    }

    this.statusControl.valueChanges.pipe(
      startWith(this.statusControl.value),
      takeUntil(this.destroy$)
    ).subscribe(() => this.applyFilter());

    this.searchControl.valueChanges.pipe(
      debounceTime(120),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(() => this.applyFilter());
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadAnalytics() {
    if (this.loading) {
      return;
    }

    const hasExistingData = this.analyticsData.length > 0;
    if (hasExistingData) {
      return;
    }

    this.loading = true;
    this.error = null;

    this.analyticsService.getAnalytics().pipe(
      timeout(10000),
      catchError(error => {
        console.error('Error loading analytics:', error);
        this.error = 'Failed to load analytics data';
        return of(this.analyticsData);
      }),
      finalize(() => {
        this.loading = false;
      })
    ).subscribe({
        next: data => {
          this.analyticsData = data;
          this.buildSearchIndex();
          this.calculateSummary();
          this.applyFilter();
        },
        error: error => {
          console.error('Error loading analytics:', error);
          this.error = 'Failed to load analytics data';
        }
      });
  }

  calculateSummary() {
    const fraudCount = this.analyticsData.filter(data => data.status === 'fraud').length;
    const passedCount = this.analyticsData.filter(data => data.status === 'passed').length;
    const totalChecked = this.analyticsData.length;

    this.summary = {
      totalChecked,
      fraudCount,
      passedCount,
      fraudRate: totalChecked ? Math.round((fraudCount / totalChecked) * 100) : 0
    };
  }

  trackByCustomerId(index: number, data: AnalyticsData): string {
    return `${data.status}-${data.customerId}`;
  }

  private applyFilter() {
    const status = this.statusControl.value;
    const keyword = this.searchControl.value.trim().toLowerCase();
    this.currentPage = 1;

    if (!keyword) {
      if (status === 'all') {
        this.filteredAnalytics = this.analyticsData;
      } else {
        const results: AnalyticsData[] = [];
        for (const account of this.analyticsData) {
          if (account.status === status) {
            results.push(account);
          }
        }
        this.filteredAnalytics = results;
      }
      this.updateVisibleAnalytics();
      return;
    }

    const results: AnalyticsData[] = [];
    for (let i = 0; i < this.analyticsData.length; i++) {
      const account = this.analyticsData[i];
      if (status !== 'all' && account.status !== status) {
        continue;
      }
      const haystack = this.analyticsSearchIndex[i] || '';
      if (haystack.includes(keyword)) {
        results.push(account);
      }
    }
    this.filteredAnalytics = results;

    this.updateVisibleAnalytics();
  }

  private buildSearchIndex() {
    this.analyticsSearchIndex = this.analyticsData.map(account => {
      const reasons = (account.reasons || []).join(' ');
      return `${account.customerId} ${reasons}`.toLowerCase();
    });
  }

  prevPage() {
    if (this.currentPage <= 1) {
      return;
    }

    this.currentPage--;
    this.updateVisibleAnalytics();
  }

  nextPage() {
    if (this.currentPage >= this.totalPages) {
      return;
    }

    this.currentPage++;
    this.updateVisibleAnalytics();
  }

  private updateVisibleAnalytics() {
    this.totalPages = Math.max(1, Math.ceil(this.filteredAnalytics.length / this.pageSize));
    if (this.currentPage > this.totalPages) {
      this.currentPage = this.totalPages;
    }

    const start = (this.currentPage - 1) * this.pageSize;
    this.visibleAnalytics = this.filteredAnalytics.slice(start, start + this.pageSize);
  }
}
