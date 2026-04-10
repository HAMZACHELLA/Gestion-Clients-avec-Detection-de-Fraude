import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { BillingService } from '../../../core/services/billing.service';
import { Customer } from '../../../core/models';
import { Subject, catchError, debounceTime, distinctUntilChanged, finalize, of, takeUntil, timeout } from 'rxjs';

@Component({
  selector: 'app-billing',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './billing.component.html'
})
export class BillingComponent implements OnInit, OnDestroy {
  accounts: Customer[] = [];
  filteredAccounts: Customer[] = [];
  visibleAccounts: Customer[] = [];
  loading = false;
  error: string | null = null;
  searchControl = new FormControl('', { nonNullable: true });
  currentPage = 1;
  readonly pageSize = 25;
  totalPages = 1;
  private readonly destroy$ = new Subject<void>();
  private readonly searchIndex = new Map<string, string>();

  constructor(private billingService: BillingService) {}

  ngOnInit() {
    const cachedAccounts = this.billingService.getCachedBillingAccounts();
    if (cachedAccounts?.length) {
      this.accounts = cachedAccounts;
      this.buildSearchIndex();
      this.applyFilter();
    }

    this.searchControl.valueChanges.pipe(
      debounceTime(120),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(() => this.applyFilter());

    this.loadAccounts();
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadAccounts() {
    if (this.loading) {
      return;
    }

    const hasExistingData = this.accounts.length > 0;
    if (hasExistingData) {
      return;
    }

    this.loading = true;
    this.error = null;

    this.billingService.getBillingAccounts().pipe(
      timeout(10000),
      catchError(error => {
        console.error('Error loading billing accounts:', error);
        this.error = 'Failed to load billing accounts';
        return of(this.accounts);
      }),
      finalize(() => {
        this.loading = false;
      })
    ).subscribe({
        next: accounts => {
          this.accounts = accounts;
          this.buildSearchIndex();
          this.applyFilter();
        },
        error: error => {
          console.error('Error loading billing accounts:', error);
          this.error = 'Failed to load billing accounts';
        }
      });
  }

  trackByAccountId(index: number, account: Customer): string {
    return account.id;
  }

  private applyFilter() {
    const keyword = this.searchControl.value.trim().toLowerCase();
    this.currentPage = 1;

    if (!keyword) {
      this.filteredAccounts = this.accounts;
      this.updateVisibleAccounts();
      return;
    }

    const results: Customer[] = [];
    for (const account of this.accounts) {
      const haystack = this.searchIndex.get(account.id) || '';
      if (haystack.includes(keyword)) {
        results.push(account);
      }
    }
    this.filteredAccounts = results;
    this.updateVisibleAccounts();
  }

  private buildSearchIndex() {
    this.searchIndex.clear();
    for (const account of this.accounts) {
      const haystack = `${account.id} ${account.name} ${account.email}`.toLowerCase();
      this.searchIndex.set(account.id, haystack);
    }
  }

  prevPage() {
    if (this.currentPage <= 1) {
      return;
    }

    this.currentPage--;
    this.updateVisibleAccounts();
  }

  nextPage() {
    if (this.currentPage >= this.totalPages) {
      return;
    }

    this.currentPage++;
    this.updateVisibleAccounts();
  }

  private updateVisibleAccounts() {
    this.totalPages = Math.max(1, Math.ceil(this.filteredAccounts.length / this.pageSize));
    if (this.currentPage > this.totalPages) {
      this.currentPage = this.totalPages;
    }

    const start = (this.currentPage - 1) * this.pageSize;
    this.visibleAccounts = this.filteredAccounts.slice(start, start + this.pageSize);
  }
}
