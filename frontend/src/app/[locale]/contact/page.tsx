'use client';

import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { toast } from '@/components/ui/use-toast';

export default function ContactPage() {
  return (
    <div className="mx-auto max-w-lg px-4 py-16">
      <Card>
        <CardHeader><CardTitle>Contact Us</CardTitle></CardHeader>
        <CardContent className="space-y-4">
          <div><Label>Name</Label><Input /></div>
          <div><Label>Email</Label><Input type="email" /></div>
          <div><Label>Message</Label><Input /></div>
          <Button onClick={() => toast({ title: 'Message sent (demo)' })}>Send</Button>
        </CardContent>
      </Card>
    </div>
  );
}
