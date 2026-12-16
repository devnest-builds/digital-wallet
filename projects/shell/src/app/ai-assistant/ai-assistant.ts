
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

interface ChatMessage {
  role: 'user' | 'assistant';
  content: string;
}

interface ChatResponse {
  answer: string;
}

@Component({
  selector: 'app-ai-assistant',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './ai-assistant.html',
  styleUrl: './ai-assistant.scss',
})
export class AiAssistant {
  private readonly http = inject(HttpClient);

  protected readonly messages = signal<ChatMessage[]>([
    {
      role: 'assistant',
      content: 'Hello! I am your Digital Wallet AI assistant. Ask me anything about budgeting, spending or managing your money.',
    },
  ]);

  protected readonly userMessage = signal('');
  protected readonly loading = signal(false);
  protected readonly error = signal('');

  protected sendMessage(): void {
    const message = this.userMessage().trim();

    if (!message || this.loading()) {
      return;
    }

    this.messages.update((current) => [
      ...current,
      { role: 'user', content: message },
    ]);

    this.userMessage.set('');
    this.error.set('');
    this.loading.set(true);

    this.http.post<ChatResponse>(
      'http://localhost:8080/api/ai/chat',
      { message },
    ).subscribe({
      next: (response) => {
        this.messages.update((current) => [
          ...current,
          { role: 'assistant', content: response.answer },
        ]);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Unable to get a response. Please try again.');
        this.loading.set(false);
      },
    });
  }
}
