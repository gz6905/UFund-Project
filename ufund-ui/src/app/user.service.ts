import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { User } from './user';
import { Need } from './need';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json'})
  };

  constructor(private http: HttpClient) { }

  private userUrl = "http://localhost:8080/users";
  
  createUser(username: string, password: string, role: string): Observable<User>{
    return this.http.post<User>(this.userUrl, {username, password, role} as User, this.httpOptions);
  }

  getUser(username: string): Observable<User>{
    return this.http.get<User>(`${this.userUrl}/${username}`);
  }

  addToBasket(username: string, needId: number, quantity: number): Observable<Need> {
    return this.http.put<Need>(`${this.userUrl}/${username}/${needId}?quantity=${quantity}`, {});
  }

  removeFromBasket(name: string, id: number): Observable<Need>{
    return this.http.delete<Need>(`${this.userUrl}/${name}/${id}`);
  }

  checkoutBasket(name: string): Observable<User>{
    return this.http.delete<User>(`${this.userUrl}/${name}/checkout`);
  }

  getBasketTotal(username: string): Observable<number> {
    return this.http.get<number>(`${this.userUrl}/${username}/basket/total`);
  }

}
