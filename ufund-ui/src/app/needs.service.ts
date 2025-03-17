import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Need } from './need';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class NeedsService {
  httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json'})
  };

  private needsURL = "http://localhost:8080/needs"

  constructor(private http: HttpClient) { }

  getNeeds(): Observable<Need[]>{
    return this.http.get<Need[]>(this.needsURL);
  }

  getNeed(id: number): Observable<Need>{
    return this.http.get<Need>(`${this.needsURL}/${id}`);
  }

  addNeed(need: Need): Observable<Need>{
    return this.http.post<Need>(this.needsURL, need, this.httpOptions);
  }

  updateNeed(need: Need): Observable<Need>{
    return this.http.put<Need>(this.needsURL, need, this.httpOptions);
  }

  deleteNeed(id: number): Observable<Need>{
    return this.http.delete<Need>(`${this.needsURL}/${id}`);
  }

  searchNeed(name: string): Observable<Need[]>{
    return this.http.get<Need[]>(`${this.needsURL}/?name=${name}`);
  }
}