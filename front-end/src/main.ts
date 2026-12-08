import { provideHttpClient } from '@angular/common/http';
import { bootstrapApplication } from '@angular/platform-browser';
import { AppComponent } from './app/app.component';

// Como no arranque de uma app TypeScript, registamos aqui os serviços globais.
bootstrapApplication(AppComponent, {
  providers: [provideHttpClient()],
}).catch((error: unknown) => console.error(error));
