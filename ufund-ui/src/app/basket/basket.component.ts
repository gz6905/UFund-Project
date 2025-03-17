import { Component, Input } from '@angular/core';
import { UserService } from '../user.service';
import { ActivatedRoute } from '@angular/router';
import { NgFor } from '@angular/common';
import { Need } from '../need';
import { User } from '../user';
import { NeedsService } from '../needs.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-basket',
  standalone: false,
  templateUrl: './basket.component.html',
  styleUrl: './basket.component.css'
})
export class BasketComponent {
  needs: Need[] = [];
  @Input() user?: User;

  constructor(private needService: NeedsService, private userService: UserService, private route: ActivatedRoute, private location: Location){}
  ngOnInit(): void{
    this.getNeeds();
    this.getUser();
  }

  getUser(){
    var username = String(this.route.snapshot.paramMap.get("username"));
    this.userService.getUser(username).subscribe(user => this.user = user);
  }

  getNeeds(){
    this.needService.getNeeds().subscribe(needs => this.needs = needs);
  }

  // SHOULD HAVE A QUANTITY SELECT/INPUT
  addToBasket(id: number){
    this.userService.addToBasket(String(this.user?.username), id).subscribe(need => this.user?.basket.push(need));
  }

  // CHECK THIS
  removeFromBasket(id: number){
    this.userService.removeFromBasket(String(this.user?.username), id).subscribe(need => this.user?.basket.splice(this.user?.basket.indexOf(need), 1));
  }

  // SHOULD REMOVE QUANTITY FROM CUPBOARD (probably use update from cupboard.ts?)
  checkoutBasket(){
    this.userService.checkoutBasket(String(this.user?.username)).subscribe();
    this.user?.basket.splice(0, this.user.basket.length);
  }

  logout(){
    this.location.back();
  }
}
