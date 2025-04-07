import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { CupboardComponent } from './cupboard/cupboard.component';
import { AuthModule } from './auth/auth.module';
import { FormsModule } from '@angular/forms';
import { LoginComponent } from './login/login.component';
import { BasketComponent } from './basket/basket.component';
import { BundlesComponent } from './bundles/bundles.component';

@NgModule({
  declarations: [
    AppComponent,
    CupboardComponent,
    LoginComponent,
    BasketComponent,
    BundlesComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    AuthModule,
    HttpClientModule
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
