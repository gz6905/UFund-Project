import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Bundle } from './bundle';
import { Observable } from 'rxjs';
import { Need } from './need';

@Injectable({
  providedIn: 'root'
})
export class BundlesService {
  httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json'})
  };

  private bundlesURL = "http://localhost:8080/bundles"

  constructor(private http: HttpClient) { }

  getBundle(name: string): Observable<Bundle>{
    return this.http.get<Bundle>(`${this.bundlesURL}/${name}`)
  }

  getBundles(): Observable<Bundle[]>{
    return this.http.get<Bundle[]>(`${this.bundlesURL}/all`);
  }

  addNeed(name: string, need: Need, quantity: number): Observable<Need>{
    return this.http.put<Need>(`${this.bundlesURL}/${name}/${quantity}`, need, this.httpOptions)
  }

  createBundle(name: string): Observable<Bundle>{
    return this.http.post<Bundle>(`${this.bundlesURL}/${name}`, name, this.httpOptions)
  }

  removeNeed(name: string, need: Need): Observable<Need>{
    return this.http.delete<Need>(`${this.bundlesURL}/${name}/remove`, {body: need})
  }

  deleteBundle(name: string): Observable<Bundle>{
    return this.http.delete<Bundle>(`${this.bundlesURL}/${name}`)
  }

  findTotal(bundle: Bundle): number{
    var sum = 0;
    for(let i = 0; i < bundle.needs.length; i++){
      sum += bundle.needs[i].cost * bundle.needs[i].quantity;
    }
    bundle.cost = sum;
    return sum;
  }
}
