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
}
