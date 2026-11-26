import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard.component';
import { VehiculesComponent } from './pages/vehicules.component';
import { ClientsComponent } from './pages/clients.component';
import { LocationsComponent } from './pages/locations.component';
import { NewVehiculeComponent } from './pages/new-vehicule.component';
import { NewClientComponent } from './pages/new-client.component';
import { NewLocationComponent } from './pages/new-location.component';
export const routes: Routes=[{path:'',pathMatch:'full',redirectTo:'dashboard'},{path:'dashboard',component:DashboardComponent},{path:'vehicules',component:VehiculesComponent},{path:'vehicules/new',component:NewVehiculeComponent},{path:'clients',component:ClientsComponent},{path:'clients/new',component:NewClientComponent},{path:'locations',component:LocationsComponent},{path:'locations/new',component:NewLocationComponent},{path:'**',redirectTo:'dashboard'}];
