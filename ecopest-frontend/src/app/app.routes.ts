import { Routes } from '@angular/router';
import { Homecomponent } from './components/homecomponent/homecomponent';
import { Pestcomponent } from './components/pestcomponent/pestcomponent';
import { Pestlistcomponent } from './components/pestcomponent/pestlistcomponent/pestlistcomponent';
import { Pestinsertcomponent } from './components/pestcomponent/pestinsertcomponent/pestinsertcomponent';
import { Pestupdatecomponent } from './components/pestcomponent/pestupdatecomponent/pestupdatecomponent';
import { Pestidentifycomponent } from './components/pestcomponent/pestidentifycomponent/pestidentifycomponent';
import { Pestcatalogcomponent } from './components/pestcomponent/pestcatalogcomponent/pestcatalogcomponent';
import { Pestviewcomponent } from './components/pestcomponent/pestviewcomponent/pestviewcomponent';
import { Businesscomponent } from './components/businesscomponent/businesscomponent';
import { Businesslistcomponent } from './components/businesscomponent/businesslistcomponent/businesslistcomponent';
import { Businessinsertcomponent } from './components/businesscomponent/businessinsertcomponent/businessinsertcomponent';
import { Businessupdatecomponent } from './components/businesscomponent/businessupdatecomponent/businessupdatecomponent';
import { Businessviewcomponent } from './components/businesscomponent/businessviewcomponent/businessviewcomponent';
import { Rolecomponent } from './components/rolecomponent/rolecomponent';
import { Rolelistcomponent } from './components/rolecomponent/rolelistcomponent/rolelistcomponent';
import { Roleinsertcomponent } from './components/rolecomponent/roleinsertcomponent/roleinsertcomponent';
import { Roleupdatecomponent } from './components/rolecomponent/roleupdatecomponent/roleupdatecomponent';
import { Usercomponent } from './components/usercomponent/usercomponent';
import { Userlistcomponent } from './components/usercomponent/userlistcomponent/userlistcomponent';
import { Userinsertcomponent } from './components/usercomponent/userinsertcomponent/userinsertcomponent';
import { Userupdatecomponent } from './components/usercomponent/userupdatecomponent/userupdatecomponent';
import { Userprofilecomponent } from './components/usercomponent/userprofilecomponent/userprofilecomponent';
import { Inspectioncomponent } from './components/inspectioncomponent/inspectioncomponent';
import { Inspectionlistcomponent } from './components/inspectioncomponent/inspectionlistcomponent/inspectionlistcomponent';
import { Inspectioninsertcomponent } from './components/inspectioncomponent/inspectioninsertcomponent/inspectioninsertcomponent';
import { Inspectionupdatecomponent } from './components/inspectioncomponent/inspectionupdatecomponent/inspectionupdatecomponent';
import { Incidentcomponent } from './components/incidentcomponent/incidentcomponent';
import { Incidentlistcomponent } from './components/incidentcomponent/incidentlistcomponent/incidentlistcomponent';
import { Incidentinsertcomponent } from './components/incidentcomponent/incidentinsertcomponent/incidentinsertcomponent';
import { Incidentupdatecomponent } from './components/incidentcomponent/incidentupdatecomponent/incidentupdatecomponent';
import { Incidentviewcomponent } from './components/incidentcomponent/incidentviewcomponent/incidentviewcomponent';
import { Evidencecomponent } from './components/evidencecomponent/evidencecomponent';
import { Evidencelistcomponent } from './components/evidencecomponent/evidencelistcomponent/evidencelistcomponent';
import { Evidenceinsertcomponent } from './components/evidencecomponent/evidenceinsertcomponent/evidenceinsertcomponent';
import { Evidenceupdatecomponent } from './components/evidencecomponent/evidenceupdatecomponent/evidenceupdatecomponent';
import { Evidenceviewcomponent } from './components/evidencecomponent/evidenceviewcomponent/evidenceviewcomponent';
import { Recommendationcomponent } from './components/recommendationcomponent/recommendationcomponent';
import { Recommendationbybusinesscomponent } from './components/recommendationcomponent/recommendationbybusinesscomponent/recommendationbybusinesscomponent';
import { Recommendationlistcomponent } from './components/recommendationcomponent/recommendationlistcomponent/recommendationlistcomponent';
import { Recommendationinsertcomponent } from './components/recommendationcomponent/recommendationinsertcomponent/recommendationinsertcomponent';
import { Recommendationupdatecomponent } from './components/recommendationcomponent/recommendationupdatecomponent/recommendationupdatecomponent';
import { Weathercomponent } from './components/weathercomponent/weathercomponent';
import { Weatherlistcomponent } from './components/weathercomponent/weatherlistcomponent/weatherlistcomponent';
import { Weatherinsertcomponent } from './components/weathercomponent/weatherinsertcomponent/weatherinsertcomponent';
import { Weatherupdatecomponent } from './components/weathercomponent/weatherupdatecomponent/weatherupdatecomponent';
import { Dashboardcomponent } from './components/dashboardcomponent/dashboardcomponent';
import { Graficoscomponent } from './components/graficoscomponent/graficoscomponent';
import { Logincomponent } from './components/logincomponent/logincomponent';
import { Landingcomponent } from './components/landingcomponent/landingcomponent';
import { Terminoscomponent } from './components/terminoscomponent/terminoscomponent';
import { seguridadGuard, rolGuard } from './guards/seguridadguard';

import { ROLES_GESTION_DATOS } from './services/loginservice';
const SOLO_ADMIN = ['ROLE_ADMIN'];
export const routes: Routes = [
  {
    path: 'terminos',
    title: 'Términos y condiciones',
    component: Terminoscomponent,
  },
  {
    path: 'login',
    title: 'Iniciar sesión',
    component: Logincomponent,
  },
  {
    // Landing page publica (sin iniciar sesion)
    path: 'inicio',
    title: 'Control de plagas',
    component: Landingcomponent,
  },
  {
    path: '',
    component: Homecomponent,
    title: 'Inicio',
    canActivate: [seguridadGuard],
  },
    {
    path: 'dashboard',
    title: 'Dashboard',
    component: Dashboardcomponent,
    canActivate: [seguridadGuard],
  },
  {
    path: 'graficos',
    title: 'Gráficos',
    component: Graficoscomponent,
    canActivate: [seguridadGuard],
  },

  {
    path: 'plagas',
    title: 'Plagas',
    component: Pestcomponent,
    canActivate: [seguridadGuard],
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Lista de Plagas',
        component: Pestlistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Plaga',
        component: Pestinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Plaga',
        component: Pestupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'ver/:id',
        title: 'Detalle de la plaga',
        component: Pestviewcomponent,
      },
      {
        path: 'catalogo',
        title: 'Catálogo de plagas',
        component: Pestcatalogcomponent,
      },
      {
        path: 'identificar',
        title: 'Identificar plaga',
        component: Pestidentifycomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
    ],
  },

  {
    path: 'empresas',
    title: 'Empresas',
    component: Businesscomponent,
    canActivate: [seguridadGuard],
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Lista de Empresas',
        component: Businesslistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Empresa',
        component: Businessinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Empresa',
        component: Businessupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
      path: 'ver/:id',
      title: 'Detalle de la empresa',
      component: Businessviewcomponent,
      },
    ],
  },

  {
    path: 'roles',
    title: 'Roles',
    component: Rolecomponent,
    canActivate: [seguridadGuard, rolGuard],
    data: { roles: SOLO_ADMIN },
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Lista de Roles',
        component: Rolelistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Rol',
        component: Roleinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: SOLO_ADMIN },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Rol',
        component: Roleupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: SOLO_ADMIN },
      },
    ],
  },

  {
    path: 'usuarios',
    title: 'Usuarios',
    component: Usercomponent,
    canActivate: [seguridadGuard, rolGuard],
    data: { roles: SOLO_ADMIN },
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Lista de Usuarios',
        component: Userlistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Usuario',
        component: Userinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: SOLO_ADMIN },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Usuario',
        component: Userupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: SOLO_ADMIN },
      },
      {
        path: 'perfil/:id',
        title: 'Perfil del usuario',
        component: Userprofilecomponent,
      },
    ],
  },

  {
    path: 'inspecciones',
    title: 'Inspecciones',
    component: Inspectioncomponent,
    canActivate: [seguridadGuard],
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Lista de Inspecciones',
        component: Inspectionlistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Inspección',
        component: Inspectioninsertcomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Inspección',
        component: Inspectionupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
    ],
  },

  
  {
    path: 'incidentes',
    title: 'Incidentes',
    component: Incidentcomponent,
    canActivate: [seguridadGuard],
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Lista de Incidentes',
        component: Incidentlistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Incidente',
        component: Incidentinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Incidente',
        component: Incidentupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'ver/:id',
        title: 'Detalle del incidente',
        component: Incidentviewcomponent,
      },
    ],
  },


  {
    path: 'evidencias',
    title: 'Evidencias',
    component: Evidencecomponent,
    canActivate: [seguridadGuard],
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Lista de Evidencias',
        component: Evidencelistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Evidencia',
        component: Evidenceinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Evidencia',
        component: Evidenceupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'ver/:id',
        title: 'Detalle de la evidencia',
        component: Evidenceviewcomponent,
      },
    ],
  },

  {
    path: 'recomendaciones',
    title: 'Recomendaciones',
    component: Recommendationcomponent,
    canActivate: [seguridadGuard],
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'empresas',
        title: 'Recomendaciones por empresa',
        component: Recommendationbybusinesscomponent,
      },
      {
        path: 'listar',
        title: 'Lista de Recomendaciones',
        component: Recommendationlistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Recomendación',
        component: Recommendationinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Recomendación',
        component: Recommendationupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
    ],
  },

  {
    path: 'clima',
    title: 'Clima',
    component: Weathercomponent,
    canActivate: [seguridadGuard],
    children: [
      {
        path: '',
        redirectTo: 'listar',
        pathMatch: 'full',
      },
      {
        path: 'listar',
        title: 'Clima por empresa',
        component: Weatherlistcomponent,
      },
      {
        path: 'insertar',
        title: 'Registro de Clima',
        component: Weatherinsertcomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
      {
        path: 'editar/:id',
        title: 'Actualizar Clima',
        component: Weatherupdatecomponent,
        canActivate: [rolGuard],
        data: { roles: ROLES_GESTION_DATOS },
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
