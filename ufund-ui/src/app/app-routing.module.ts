import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthComponent } from './auth/auth.component';
import { AuthGuard } from './auth/auth.guard';
import { LoginComponent } from './login/login.component';
import { BasketComponent } from './basket/basket.component';
import { CupboardComponent } from './cupboard/cupboard.component';
import { BundlesComponent } from './bundles/bundles.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: AuthComponent, canActivate: [AuthGuard] },
  { path: 'user/:username', component: BasketComponent },
  { path: 'admin', component: CupboardComponent},
  { path: 'bundle/:name', component: BundlesComponent},
  { path: '', redirectTo: '/login', pathMatch: 'full' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
