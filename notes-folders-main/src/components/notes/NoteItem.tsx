import { Note } from '@/hooks/useNotes';
import { Button } from '@/components/ui/button';
import { 
  DropdownMenu, 
  DropdownMenuContent, 
  DropdownMenuItem, 
  DropdownMenuTrigger 
} from '@/components/ui/dropdown-menu';
import { 
  MoreVertical, 
  Trash2, 
  Clock, 
  Image as ImageIcon, 
  Mic, 
  Video, 
  FileText, 
  Link as LinkIcon 
} from 'lucide-react';
import { format } from 'date-fns';
import { ru } from 'date-fns/locale';
import { cn } from '@/lib/utils';

interface NoteItemProps {
  note: Note;
  onDelete: () => void;
}

export function NoteItem({ note, onDelete }: NoteItemProps) {
  const renderContent = () => {
    switch (note.type) {
      case 'image':
        return (
          <div className="space-y-2">
            {note.file_url && (
              <img 
                src={note.file_url} 
                alt={note.file_name || 'Image'} 
                className="max-w-full rounded-lg max-h-80 object-cover"
              />
            )}
            {note.content && <p className="text-sm">{note.content}</p>}
          </div>
        );
      
      case 'audio':
        return (
          <div className="space-y-2">
            <div className="flex items-center gap-2 text-muted-foreground">
              <Mic className="h-4 w-4" />
              <span className="text-sm">Голосовое сообщение</span>
            </div>
            {note.file_url && (
              <audio controls className="w-full">
                <source src={note.file_url} />
              </audio>
            )}
            {note.content && <p className="text-sm">{note.content}</p>}
          </div>
        );
      
      case 'video':
        return (
          <div className="space-y-2">
            <div className="flex items-center gap-2 text-muted-foreground">
              <Video className="h-4 w-4" />
              <span className="text-sm">Видео</span>
            </div>
            {note.file_url && (
              <video controls className="w-full rounded-lg max-h-80">
                <source src={note.file_url} />
              </video>
            )}
            {note.content && <p className="text-sm">{note.content}</p>}
          </div>
        );
      
      case 'file':
        return (
          <div className="space-y-2">
            <a 
              href={note.file_url || '#'} 
              target="_blank" 
              rel="noopener noreferrer"
              className="flex items-center gap-2 text-primary hover:underline"
            >
              <FileText className="h-4 w-4" />
              <span className="text-sm">{note.file_name || 'Файл'}</span>
            </a>
            {note.content && <p className="text-sm">{note.content}</p>}
          </div>
        );
      
      case 'link':
        return (
          <div className="space-y-2">
            <a 
              href={note.link_url || '#'} 
              target="_blank" 
              rel="noopener noreferrer"
              className="block p-3 bg-secondary rounded-lg hover:bg-secondary/80 transition-colors"
            >
              <div className="flex items-center gap-2 text-primary">
                <LinkIcon className="h-4 w-4" />
                <span className="text-sm font-medium">{note.link_title || note.link_url}</span>
              </div>
              {note.link_description && (
                <p className="text-xs text-muted-foreground mt-1">{note.link_description}</p>
              )}
            </a>
            {note.content && <p className="text-sm mt-2">{note.content}</p>}
          </div>
        );
      
      default:
        return <p className="text-sm whitespace-pre-wrap">{note.content}</p>;
    }
  };

  const getTypeIcon = () => {
    switch (note.type) {
      case 'image': return <ImageIcon className="h-3 w-3" />;
      case 'audio': return <Mic className="h-3 w-3" />;
      case 'video': return <Video className="h-3 w-3" />;
      case 'file': return <FileText className="h-3 w-3" />;
      case 'link': return <LinkIcon className="h-3 w-3" />;
      default: return null;
    }
  };

  return (
    <div className={cn(
      "group relative bg-message-bubble rounded-2xl p-4 shadow-telegram",
      "hover:shadow-md transition-shadow"
    )}>
      <div className="flex items-start justify-between gap-2">
        <div className="flex-1 min-w-0">
          {renderContent()}
        </div>
        
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button 
              variant="ghost" 
              size="icon" 
              className="h-6 w-6 opacity-0 group-hover:opacity-100 transition-opacity"
            >
              <MoreVertical className="h-4 w-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end">
            <DropdownMenuItem onClick={onDelete} className="text-destructive">
              <Trash2 className="mr-2 h-4 w-4" />
              Удалить
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </div>
      
      <div className="flex items-center gap-2 mt-2 text-xs text-muted-foreground">
        {getTypeIcon()}
        <span>
          {format(new Date(note.created_at), 'HH:mm, d MMM', { locale: ru })}
        </span>
        {note.is_scheduled && (
          <span className="flex items-center gap-1 text-warning">
            <Clock className="h-3 w-3" />
            Отложено
          </span>
        )}
      </div>
    </div>
  );
}
