import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { AppComponent } from './app/app.component';
bootstrapApplication(AppComponent,{providers:[provideHttpClient(withInterceptors([(req,next)=>{const token=sessionStorage.getItem('token');return next(token&&req.url.startsWith('/api/')?req.clone({setHeaders:{Authorization:`Bearer ${token}`}}):req); }]))]}).catch(console.error);
