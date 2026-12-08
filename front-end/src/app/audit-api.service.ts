import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface AuditLog {
  id: string;
  sourceSystem: string;
  payload: string;
}

export interface ImportRejection {
  rejectionId: number;
  id: string;
  sourceSystem: string;
  reason: string;
}

// Centraliza os endpoints para que o componente não espalhe URLs pela interface.
@Injectable({ providedIn: 'root' })
export class AuditApiService {
  private readonly http = inject(HttpClient);

  getAuditLog(id: string): Observable<AuditLog> {
    // O caminho relativo passa pelo proxy local; encodeURIComponent codifica caracteres especiais do ID.
    return this.http.get<AuditLog>(`/api/v1/audit-logs/${encodeURIComponent(id)}`);
  }

  getRejections(): Observable<ImportRejection[]> {
    // O backend devolve dados preparados para a interface, sem o payload rejeitado.
    return this.http.get<ImportRejection[]>('/api/v1/audit-log-import/rejections');
  }
}
