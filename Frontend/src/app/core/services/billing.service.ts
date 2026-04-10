import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Customer } from '../models';
import { CustomerService } from './customer.service';

@Injectable({
  providedIn: 'root'
})
export class BillingService {
  constructor(private customerService: CustomerService) {}

  getBillingAccounts(): Observable<Customer[]> {
    return this.customerService.getCustomers();
  }

  getCachedBillingAccounts(): Customer[] | null {
    return this.customerService.getCachedCustomers();
  }
}
