import { useRef, useEffect } from 'react';
import { Note } from '@/hooks/useNotes';
import { NoteItem } from './NoteItem';
import { Loader2, MessageSquare } from 'lucide-react';
import { ScrollArea } from '@/components/ui/scroll-area';

interface NotesFeedProps {
  notes: Note[];
  loading: boolean;
  onDeleteNote: (id: string) => void;
}

export function NotesFeed({ notes, loading, onDeleteNote }: NotesFeedProps) {
  const scrollRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
    }
  }, [notes]);

  if (loading) {
    return (
      <div className="flex-1 flex items-center justify-center">
        <Loader2 className="h-8 w-8 animate-spin text-primary" />
      </div>
    );
  }

  if (notes.length === 0) {
    return (
      <div className="flex-1 flex items-center justify-center">
        <div className="text-center text-muted-foreground">
          <MessageSquare className="h-16 w-16 mx-auto mb-4 opacity-30" />
          <p className="text-lg font-medium">Пока нет заметок</p>
          <p className="text-sm">Напишите что-нибудь внизу</p>
        </div>
      </div>
    );
  }

  return (
    <ScrollArea className="flex-1 px-4" ref={scrollRef}>
      <div className="py-4 space-y-3 max-w-3xl mx-auto">
        {notes.map((note, index) => (
          <div 
            key={note.id} 
            className="animate-slide-up"
            style={{ animationDelay: `${index * 50}ms` }}
          >
            <NoteItem note={note} onDelete={() => onDeleteNote(note.id)} />
          </div>
        ))}
      </div>
    </ScrollArea>
  );
}
