import { Component } from '@angular/core';
import { UserService } from '../user.service';

@Component({
  selector: 'app-basket',
  standalone: false,
  templateUrl: './basket.component.html',
  styleUrl: './basket.component.css'
})
export class BasketComponent {
  constructor(private userService: UserService){}
  createDummy(){
    this.userService.createUser("dummy", "dummypass", "USER").subscribe();
  }
}
