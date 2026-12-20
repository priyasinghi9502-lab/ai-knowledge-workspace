
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpParams } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

@Component({
    selector: 'app-root',
    standalone: true,
    imports: [CommonModule, FormsModule],
    templateUrl: './app.component.html'
})
export class AppComponent {

    private http = inject(HttpClient);

    // Application state
    page = signal('Workspaces');
    busy = signal(false);
    error = signal('');
    notice = signal('');

    // Workspace and document state
    workspaces = signal<any[]>([]);
    docs = signal<any[]>([]);
    selected = 'ALL';

    // Chat and search state
    results = signal<any[]>([]);
    conversation = signal<any[]>([]);
    suggestions = signal<string[]>([]);
    summary = signal('');

    // Admin and backend health state
    stats = signal<any>(null);
    health = signal<any>(null);

    // User state
    user = signal<any>(
        JSON.parse(sessionStorage.getItem('user') || 'null')
    );

    // Workspace form properties
    name = '';
    description = '';
    department = '';
    tags = '';
    editing = '';

    // Chat and search properties
    query = '';
    search = '';
    format = '';
    topK = 5;

    // Document upload properties
    files: File[] = [];

    // Authentication properties
    email = '';
    password = '';
    fullName = '';
    register = false;

    constructor() {
        void this.run(async () => {
            await this.refresh();
            this.health.set(await this.get('/health'));
        });
    }

    // ==================================================
    // HTTP REQUEST METHODS
    // ==================================================

    get<T = any>(
        path: string,
        params: Record<string, string> = {}
    ) {
        return firstValueFrom(
            this.http.get<T>('/api' + path, {
                params: new HttpParams({
                    fromObject: params
                })
            })
        );
    }

    post<T = any>(path: string, body: any) {
        return firstValueFrom(
            this.http.post<T>('/api' + path, body)
        );
    }

    // ==================================================
    // REQUEST STATE AND ERROR HANDLING
    // ==================================================

    async run(fn: () => Promise<void>) {
        if (this.busy()) {
            return;
        }

        this.busy.set(true);
        this.error.set('');
        this.notice.set('');

        try {
            await fn();
        } catch (e: any) {
            this.error.set(
                e?.error?.message ||
                e?.error?.error ||
                e?.message ||
                'Request failed'
            );
        } finally {
            this.busy.set(false);
        }
    }

    // ==================================================
    // NAVIGATION AND DATA REFRESH
    // ==================================================

    async refresh() {
        this.workspaces.set(
            await this.get('/workspaces')
        );

        if (
            this.selected !== 'ALL' &&
            !this.workspaces().some(w => w.id === this.selected)
        ) {
            this.selected = 'ALL';
        }

        this.docs.set(
            await this.get('/documents', {
                workspaceId: this.selected
            })
        );
    }

    navigate(p: string) {
        this.page.set(p);

        if (p === 'Admin') {
            void this.run(async () => {
                this.stats.set(
                    await this.get('/admin/stats')
                );

                this.health.set(
                    await this.get('/health')
                );
            });
        } else if (p === 'Documents' || p === 'Workspaces') {
            void this.run(() => this.refresh());
        }
    }

    select(id: string) {
        this.selected = id;

        this.conversation.set([]);
        this.results.set([]);
        this.suggestions.set([]);

        void this.run(() => this.refresh());
    }

    // ==================================================
    // WORKSPACE MANAGEMENT
    // ==================================================

    reset() {
        this.editing = '';
        this.name = '';
        this.description = '';
        this.department = '';
        this.tags = '';
    }

    edit(w: any) {
        this.editing = w.id;
        this.name = w.name;
        this.description = w.description || '';
        this.department = w.department || '';
        this.tags = (w.tags || []).join(', ');
    }

    save() {
        void this.run(async () => {
            const body = {
                name: this.name,
                description: this.description,
                department: this.department,
                tags: this.tags
                    .split(',')
                    .map(t => t.trim())
                    .filter(Boolean)
            };

            if (this.editing) {
                await firstValueFrom(
                    this.http.put(
                        '/api/workspaces/' +
                        encodeURIComponent(this.editing),
                        body
                    )
                );
            } else {
                await this.post('/workspaces', body);
            }

            this.reset();

            await this.refresh();

            this.notice.set('Workspace saved');
        });
    }

    // ==================================================
    // DELETE WORKSPACE OR DOCUMENT
    // ==================================================

    remove(kind: string, id: string) {
        if (!confirm('Permanently delete this ' + kind + '?')) {
            return;
        }

        void this.run(async () => {
            await firstValueFrom(
                this.http.delete(
                    '/api/' +
                    kind +
                    's/' +
                    encodeURIComponent(id)
                )
            );

            await this.refresh();

            this.notice.set('Deleted');
        });
    }

    // ==================================================
    // DOCUMENT MANAGEMENT
    // ==================================================

    pick(e: Event) {
        this.files = Array.from(
            (e.target as HTMLInputElement).files || []
        );
    }

    upload(input: HTMLInputElement) {
        void this.run(async () => {
            const data = new FormData();

            data.append('workspaceId', this.selected);

            this.files.forEach(f => {
                data.append('files', f);
            });

            await this.post('/documents/upload', data);

            this.files = [];
            input.value = '';

            await this.refresh();

            this.notice.set('Documents uploaded');
        });
    }

    summarize(id: string) {
        void this.run(async () => {
            this.summary.set(
                (
                    await this.post(
                        '/documents/' +
                        encodeURIComponent(id) +
                        '/summary',
                        {}
                    )
                ).summary
            );
        });
    }

    // ==================================================
    // AI CHAT AND QUESTION SUGGESTIONS
    // ==================================================

    ask() {
        const q = this.query.trim();

        if (!q) {
            return;
        }

        void this.run(async () => {
            const response = await this.post('/chat/query', {
                workspaceId: this.selected,
                query: q,
                topK: this.topK
            });

            this.conversation.update(v => [
                ...v,
                {
                    question: q,
                    ...response
                }
            ]);

            this.query = '';
        });
    }

    suggest() {
        void this.run(async () => {
            this.suggestions.set(
                (
                    await this.post('/chat/suggest-questions', {
                        workspaceId: this.selected
                    })
                ).questions
            );
        });
    }

    // ==================================================
    // SEMANTIC SEARCH
    // ==================================================

    find() {
        void this.run(async () => {
            this.results.set(
                await this.get('/search', {
                    q: this.search,
                    workspaceId: this.selected,
                    format: this.format
                })
            );
        });
    }

    // ==================================================
    // AUTHENTICATION
    // ==================================================

    auth() {
        void this.run(async () => {
            const r = await this.post(
                '/auth/' + (this.register ? 'register' : 'login'),
                {
                    email: this.email,
                    password: this.password,
                    fullName: this.fullName
                }
            );

            sessionStorage.setItem('token', r.token);

            sessionStorage.setItem(
                'user',
                JSON.stringify(r.user)
            );

            this.user.set(r.user);
            this.password = '';
            this.page.set('Workspaces');

            await this.refresh();
        });
    }

    logout() {
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('user');

        this.user.set(null);
        this.page.set('Account');

        this.workspaces.set([]);
        this.docs.set([]);
        this.conversation.set([]);
        this.results.set([]);
        this.stats.set(null);
    }
}
