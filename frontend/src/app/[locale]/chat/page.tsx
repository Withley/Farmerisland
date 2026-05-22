'use client';

import { Suspense, useEffect, useState, useRef } from 'react';
import { useSearchParams } from 'next/navigation';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card } from '@/components/ui/card';
import { api, type ApiResponse } from '@/lib/api';
import type { Chat, Message } from '@/types';
import { useAuthStore } from '@/store/auth-store';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const WS_URL = (process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api').replace('/api', '/api/ws');

function ChatContent() {
  const { user, token } = useAuthStore();
  const searchParams = useSearchParams();
  const [chats, setChats] = useState<Chat[]>([]);
  const [activeChat, setActiveChat] = useState<Chat | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);
  const [text, setText] = useState('');
  const stompRef = useRef<Client | null>(null);

  useEffect(() => {
    if (token) {
      api.get<ApiResponse<Chat[]>>('/chats').then((r) => {
        setChats(r.data.data);
        const chatId = searchParams.get('chatId');
        if (chatId) {
          const c = r.data.data.find((x) => x.id === Number(chatId));
          if (c) setActiveChat(c);
        }
      });
    }
  }, [token, searchParams]);

  useEffect(() => {
    if (activeChat && token) {
      api.get<ApiResponse<Message[]>>(`/chats/${activeChat.id}/messages`).then((r) => setMessages(r.data.data));
    }
  }, [activeChat, token]);

  useEffect(() => {
    if (!token || !activeChat) return;
    const client = new Client({
      webSocketFactory: () => new SockJS(WS_URL) as unknown as WebSocket,
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe(`/topic/chat/${activeChat.id}`, (msg) => {
          const body = JSON.parse(msg.body) as Message;
          setMessages((prev) => {
            if (prev.some((m) => m.id === body.id)) return prev;
            return [...prev, body];
          });
        });
      },
    });
    client.activate();
    stompRef.current = client;
    return () => { client.deactivate(); };
  }, [activeChat, token]);

  const send = async () => {
    if (!text.trim() || !activeChat) return;
    const res = await api.post<ApiResponse<Message>>('/chats/messages', {
      chatId: activeChat.id,
      content: text,
    });
    setMessages((prev) => {
      if (prev.some((m) => m.id === res.data.data.id)) return prev;
      return [...prev, res.data.data];
    });
    setText('');
  };

  if (!token) return <p className="p-12 text-center">Please login to use chat.</p>;

  return (
    <div className="mx-auto flex h-[calc(100vh-8rem)] max-w-6xl gap-4 px-4 py-6">
      <div className="w-72 shrink-0 space-y-2 overflow-y-auto">
        {chats.map((c) => (
          <Card
            key={c.id}
            className={`cursor-pointer p-4 ${activeChat?.id === c.id ? 'ring-2 ring-eco-500' : ''}`}
            onClick={() => setActiveChat(c)}
          >
            <p className="font-medium">{c.farmerName}</p>
            <p className="text-xs text-muted-foreground">{c.consumerName}</p>
          </Card>
        ))}
      </div>
      <div className="flex flex-1 flex-col rounded-2xl border bg-card">
        {activeChat ? (
          <>
            <div className="border-b p-4 font-semibold">{activeChat.farmerName}</div>
            <div className="flex-1 space-y-3 overflow-y-auto p-4">
              {messages.map((m) => (
                <div
                  key={m.id}
                  className={`max-w-[80%] rounded-2xl px-4 py-2 ${
                    m.senderId === user?.id ? 'ml-auto bg-eco-600 text-white' : 'bg-muted'
                  }`}
                >
                  <p className="text-xs opacity-70">{m.senderName}</p>
                  <p>{m.content}</p>
                </div>
              ))}
            </div>
            <div className="flex gap-2 border-t p-4">
              <Input value={text} onChange={(e) => setText(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && send()} />
              <Button onClick={send}>Send</Button>
            </div>
          </>
        ) : (
          <p className="m-auto text-muted-foreground">Select a conversation</p>
        )}
      </div>
    </div>
  );
}

export default function ChatPage() {
  return (
    <Suspense fallback={<p className="p-12 text-center">Loading chat...</p>}>
      <ChatContent />
    </Suspense>
  );
}
