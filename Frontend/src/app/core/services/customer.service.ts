import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, map, shareReplay, tap, throwError } from 'rxjs';
import { Customer, CustomerApiDto, CustomerPayload } from '../models';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CustomerService {
  private apiUrl = `${environment.apiBaseUrl}/api/customers`;
  private customersCache$?: Observable<Customer[]>;
  private customersSnapshot: Customer[] = [];

  constructor(private http: HttpClient) {}

  getCustomers(): Observable<Customer[]> {
    if (!this.customersCache$) {
      this.customersCache$ = this.http.get<CustomerApiDto[]>(this.apiUrl).pipe(
        map(customers => customers.map(customer => this.mapCustomer(customer))),
        tap(customers => {
          this.customersSnapshot = customers;
        }),
        catchError(error => {
          this.resetCache(true);
          return throwError(() => error);
        }),
        shareReplay(1)
      );
    }

    return this.customersCache$;
  }

  getCachedCustomers(): Customer[] | null {
    return this.customersSnapshot.length > 0 ? this.customersSnapshot : null;
  }

  createCustomer(customer: CustomerPayload): Observable<Customer> {
    const payload: CustomerPayload = {
      ...customer,
      registeredDate: customer.registeredDate || new Date().toISOString().split('T')[0]
    };
    return this.http.post<CustomerApiDto>(`${this.apiUrl}/create`, payload).pipe(
      map(createdCustomer => this.mapCustomer(createdCustomer)),
      tap(() => this.resetCache())
    );
  }

  updateCustomer(id: string, customer: CustomerPayload): Observable<Customer> {
    const payload: CustomerPayload = {
      ...customer
    };

    if (!payload.registeredDate) {
      delete payload.registeredDate;
    }

    return this.http.put<CustomerApiDto>(`${this.apiUrl}/update/${id}`, payload).pipe(
      map(updatedCustomer => this.mapCustomer(updatedCustomer)),
      tap(() => this.resetCache())
    );
  }

  deleteCustomer(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      tap(() => this.resetCache())
    );
  }

  private mapCustomer(customer: CustomerApiDto): Customer {
    const resolvedAddress = customer.adress ?? customer.address ?? '';

    return {
      id: customer.id,
      name: customer.name,
      email: customer.email,
      address: resolvedAddress,
      dateOfBirth: customer.dateOfBirth
    };
  }

  private resetCache(keepSnapshot = false): void {
    this.customersCache$ = undefined;
    if (!keepSnapshot) {
      this.customersSnapshot = [];
    }
  }
}
