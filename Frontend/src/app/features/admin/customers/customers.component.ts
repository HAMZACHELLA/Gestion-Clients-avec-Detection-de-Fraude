import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators, FormControl } from '@angular/forms';
import { CustomerService } from '../../../core/services/customer.service';
import { Customer, CustomerPayload } from '../../../core/models';
import { Subject, debounceTime, distinctUntilChanged, takeUntil } from 'rxjs';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit, OnDestroy {
  customers: Customer[] = [];
  filteredCustomers: Customer[] = [];
  visibleCustomers: Customer[] = [];
  loading = true;
  error: string | null = null;
  showForm = false;
  editingId: string | null = null;
  form: FormGroup;
  searchControl = new FormControl('', { nonNullable: true });
  deletingId: string | null = null;
  currentPage = 1;
  readonly pageSize = 25;
  totalPages = 1;
  private readonly destroy$ = new Subject<void>();
  private readonly searchIndex = new Map<string, string>();

  constructor(
    private customerService: CustomerService,
    private fb: FormBuilder
  ) {
    this.form = this.fb.group({
      name: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      address: ['', Validators.required],
      dateOfBirth: ['', Validators.required]
    });
  }

  ngOnInit() {
    this.loadCustomers();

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

  loadCustomers() {
    this.loading = true;
    this.error = null;
    
    this.customerService.getCustomers().subscribe({
      next: customers => {
        this.customers = customers;
        this.buildSearchIndex();
        this.applyFilter();
        this.loading = false;
      },
      error: error => {
        console.error('Error loading customers:', error);
        this.error = 'Failed to load customers';
        this.loading = false;
      }
    });
  }

  openForm(customer?: Customer) {
    this.showForm = true;
    this.editingId = customer?.id || null;
    if (customer) {
      this.form.patchValue(customer);
    } else {
      this.form.reset();
    }
  }

  closeForm() {
    this.showForm = false;
    this.editingId = null;
    this.form.reset();
  }

  onSubmit() {
    if (!this.form.valid) return;

    const formValue = this.form.value as CustomerPayload;
    
    if (this.editingId) {
      this.customerService.updateCustomer(this.editingId, formValue).subscribe({
        next: () => {
          this.loadCustomers();
          this.closeForm();
        },
        error: error => {
          console.error('Error updating customer:', error);
          this.error = this.buildErrorMessage(error, 'Failed to update customer');
        }
      });
    } else {
      this.customerService.createCustomer({
        ...formValue,
        registeredDate: new Date().toISOString().split('T')[0]
      }).subscribe({
        next: () => {
          this.loadCustomers();
          this.closeForm();
        },
        error: error => {
          console.error('Error creating customer:', error);
          this.error = this.buildErrorMessage(error, 'Failed to create customer');
        }
      });
    }
  }

  confirmDelete(id: string) {
    this.deletingId = id;
  }

  deleteCustomer(id: string) {
    this.customerService.deleteCustomer(id).subscribe({
      next: () => {
        this.loadCustomers();
        this.deletingId = null;
      },
      error: error => {
        console.error('Error deleting customer:', error);
        this.error = 'Failed to delete customer';
        this.deletingId = null;
      }
    });
  }

  deleteSelectedCustomer() {
    if (!this.deletingId) {
      return;
    }

    this.deleteCustomer(this.deletingId);
  }

  cancelDelete() {
    this.deletingId = null;
  }

  trackByCustomerId(index: number, customer: Customer): string {
    return customer.id;
  }

  private applyFilter() {
    const keyword = this.searchControl.value.trim().toLowerCase();
    this.currentPage = 1;

    if (!keyword) {
      this.filteredCustomers = this.customers;
      this.updateVisibleCustomers();
      return;
    }

    const results: Customer[] = [];
    for (const customer of this.customers) {
      const haystack = this.searchIndex.get(customer.id) || '';
      if (haystack.includes(keyword)) {
        results.push(customer);
      }
    }
    this.filteredCustomers = results;
    this.updateVisibleCustomers();
  }

  private buildSearchIndex() {
    this.searchIndex.clear();
    for (const customer of this.customers) {
      const haystack = `${customer.name} ${customer.email}`.toLowerCase();
      this.searchIndex.set(customer.id, haystack);
    }
  }

  prevPage() {
    if (this.currentPage <= 1) {
      return;
    }

    this.currentPage--;
    this.updateVisibleCustomers();
  }

  nextPage() {
    if (this.currentPage >= this.totalPages) {
      return;
    }

    this.currentPage++;
    this.updateVisibleCustomers();
  }

  private updateVisibleCustomers() {
    this.totalPages = Math.max(1, Math.ceil(this.filteredCustomers.length / this.pageSize));
    if (this.currentPage > this.totalPages) {
      this.currentPage = this.totalPages;
    }

    const start = (this.currentPage - 1) * this.pageSize;
    this.visibleCustomers = this.filteredCustomers.slice(start, start + this.pageSize);
  }

  private buildErrorMessage(error: any, fallbackMessage: string): string {
    const message = error?.error?.message;
    if (typeof message === 'string' && message.trim().length > 0) {
      return message;
    }
    return fallbackMessage;
  }
}
