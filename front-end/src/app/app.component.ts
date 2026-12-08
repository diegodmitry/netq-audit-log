import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { AuditApiService, AuditLog, ImportRejection } from './audit-api.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AppComponent {
  private readonly api = inject(AuditApiService);

  // Separamos resultado, erro e carregamento para a página mostrar um estado de cada vez.
  readonly auditLog = signal<AuditLog | null>(null);
  readonly searchError = signal<string | null>(null);
  readonly searchLoading = signal(false);
  readonly searchedId = signal<string | null>(null);
  readonly rejections = signal<ImportRejection[]>([]);
  readonly rejectionsError = signal<string | null>(null);
  readonly rejectionsLoading = signal(false);
  // computed() deriva a lista visível do ID consultado e das rejeições recebidas da API.
  readonly matchingRejections = computed(() => {
    const id = this.searchedId();
    return id === null ? [] : this.rejections().filter((item) => item.id === id);
  });

  search(event: Event, rawId: string): void {
    // A pesquisa acontece por HTTP sem recarregar a página inteira.
    event.preventDefault();
    const id = rawId.trim();
    if (!id) {
      this.searchedId.set(null);
      this.auditLog.set(null);
      this.searchError.set('Introduz um ID para consultar.');
      return;
    }

    this.searchedId.set(id);
    this.searchLoading.set(true);
    this.searchError.set(null);
    this.auditLog.set(null);
    // A API devolve todas as rejeições; a lista visível é filtrada pelo ID pesquisado.
    this.refreshRejections();
    // Atualizamos o estado apenas quando o pedido assíncrono terminar.
    this.api.getAuditLog(id).subscribe({
      next: (log) => {
        this.auditLog.set(log);
        this.searchLoading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        // 404 é um ID ausente; outras falhas pedem verificação da ligação com o backend.
        this.searchError.set(error.status === 404
          ? `Não foi encontrado um Audit Log válido para ${id}.`
          : 'Não foi possível consultar a API. Verifica se o backend está ligado.');
        this.searchLoading.set(false);
      },
    });
  }

  refreshRejections(): void {
    this.rejectionsLoading.set(true);
    this.rejectionsError.set(null);
    this.rejections.set([]);
    this.api.getRejections().subscribe({
      next: (items) => {
        this.rejections.set(items);
        this.rejectionsLoading.set(false);
      },
      error: () => {
        this.rejectionsError.set('Não foi possível carregar as rejeições.');
        this.rejectionsLoading.set(false);
      },
    });
  }
}
